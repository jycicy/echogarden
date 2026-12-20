package com.echogarden.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.echogarden.entity.BlogUser;
import com.echogarden.entity.GuestbookMessage;
import com.echogarden.exception.GuestbookQuotaExceededException;
import com.echogarden.mapper.GuestbookMessageMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class GuestbookServiceTest {

    @Mock
    private GuestbookMessageMapper guestbookMapper;

    @Mock
    private ContentLikeService contentLikeService;

    private GuestbookService guestbookService;

    @BeforeEach
    void setUp() {
        guestbookService = new GuestbookService(guestbookMapper, contentLikeService);
    }

    @Test
    void nonAdminAllowedBelowWeeklyLimit() {
        BlogUser user = user(10L, "USER");
        when(guestbookMapper.countUserMessagesSince(eq(10L), any())).thenReturn(6L);
        when(guestbookMapper.insert(any(GuestbookMessage.class))).thenReturn(1);

        GuestbookMessage created = guestbookService.create(null, user, "第 7 条留言");

        assertNotNull(created);
        verify(guestbookMapper).lockUserQuota(10L);
        verify(guestbookMapper).insert(any(GuestbookMessage.class));
    }

    @Test
    void nonAdminBlockedAtWeeklyLimit() {
        BlogUser user = user(10L, "USER");
        when(guestbookMapper.countUserMessagesSince(eq(10L), any())).thenReturn(7L);

        GuestbookQuotaExceededException ex = assertThrows(
                GuestbookQuotaExceededException.class,
                () -> guestbookService.create(null, user, "第 8 条超限留言")
        );

        assertTrue(ex.getMessage().contains("7"));
        verify(guestbookMapper).lockUserQuota(10L);
        verify(guestbookMapper, never()).insert(any());
    }

    @Test
    void adminBypassesWeeklyLimit() {
        BlogUser admin = user(1L, "ADMIN");
        when(guestbookMapper.insert(any(GuestbookMessage.class))).thenReturn(1);

        GuestbookMessage created = guestbookService.create(null, admin, "管理员无限留言");

        assertNotNull(created);
        assertTrue(Boolean.TRUE.equals(created.getIsAdmin()));
        verify(guestbookMapper, never()).lockUserQuota(any());
        verify(guestbookMapper, never()).countUserMessagesSince(any(), any());
        verify(guestbookMapper).insert(any(GuestbookMessage.class));
    }

    @Test
    @SuppressWarnings("unchecked")
    void listIncludesWeeklyQuotaSummary() {
        when(guestbookMapper.selectPage(any(Page.class), any())).thenReturn(new Page<GuestbookMessage>());
        when(guestbookMapper.selectCount(null)).thenReturn(0L);
        when(guestbookMapper.countUserMessagesSince(eq(10L), any())).thenReturn(3L);

        Map<String, Object> userResp = guestbookService.list(1, 12, 10L, false);
        Map<String, Object> userQuota = (Map<String, Object>) userResp.get("quota");
        assertEquals(false, userQuota.get("unlimited"));
        assertEquals(7, userQuota.get("limit"));
        assertEquals(3L, userQuota.get("used"));
        assertEquals(4L, userQuota.get("remaining"));
        assertNotNull(userQuota.get("resetAt"));

        Map<String, Object> adminResp = guestbookService.list(1, 12, 1L, true);
        Map<String, Object> adminQuota = (Map<String, Object>) adminResp.get("quota");
        assertEquals(true, adminQuota.get("unlimited"));
        assertNull(adminQuota.get("remaining"));
    }

    @Test
    void moodNormalizedAndPinToggledOnRootOnly() {
        BlogUser admin = user(1L, "ADMIN");
        when(guestbookMapper.insert(any(GuestbookMessage.class))).thenReturn(1);

        GuestbookMessage validMood = guestbookService.create(null, admin, "打卡", "VISIT");
        assertEquals("visit", validMood.getMood());
        assertFalse(Boolean.TRUE.equals(validMood.getIsPinned()));

        GuestbookMessage invalidMood = guestbookService.create(null, admin, "非法心情", "evil_tag");
        assertNull(invalidMood.getMood());

        GuestbookMessage root = new GuestbookMessage();
        root.setId(99L);
        root.setParentId(null);
        root.setIsPinned(false);
        when(guestbookMapper.selectById(99L)).thenReturn(root);

        Map<String, Object> pinResp = guestbookService.togglePin(99L);
        assertEquals(true, pinResp.get("isPinned"));
        verify(guestbookMapper).updateById(root);

        GuestbookMessage reply = new GuestbookMessage();
        reply.setId(100L);
        reply.setParentId(99L);
        when(guestbookMapper.selectById(100L)).thenReturn(reply);
        assertThrows(IllegalArgumentException.class, () -> guestbookService.togglePin(100L));
    }

    private BlogUser user(Long id, String role) {
        BlogUser u = new BlogUser();
        u.setId(id);
        u.setUsername("u" + id);
        u.setDisplayName("User " + id);
        u.setRole(role);
        return u;
    }
}
