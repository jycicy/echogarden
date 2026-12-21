package com.echogarden.service;

import com.baomidou.mybatisplus.core.MybatisConfiguration;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.TableInfoHelper;
import com.echogarden.entity.AcgItem;
import com.echogarden.mapper.AcgItemMapper;
import org.apache.ibatis.builder.MapperBuilderAssistant;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class AcgServiceTest {

    @Mock
    private AcgItemMapper acgItemMapper;

    private AcgService acgService;

    @BeforeAll
    static void initTableInfo() {
        TableInfoHelper.initTableInfo(new MapperBuilderAssistant(new MybatisConfiguration(), ""), AcgItem.class);
    }

    @BeforeEach
    void setUp() {
        acgService = new AcgService(acgItemMapper);
    }

    @Test
    void createSanitizesAndDeduplicatesGallery() {
        AcgItem req = new AcgItem();
        req.setTitle("葬送的芙莉莲");
        req.setCategory("anime");
        req.setRating(10);
        req.setGallery(new String[]{" https://a.example/1.jpg ", "", "https://a.example/2.jpg", "https://a.example/1.jpg", null});

        AcgItem created = acgService.create(req);

        ArgumentCaptor<AcgItem> captor = ArgumentCaptor.forClass(AcgItem.class);
        verify(acgItemMapper).insert(captor.capture());
        AcgItem saved = captor.getValue();

        assertArrayEquals(new String[]{"https://a.example/1.jpg", "https://a.example/2.jpg"}, saved.getGallery());
        assertEquals(0, saved.getLikesCount());
        assertEquals("ANIME", created.getCategory());
    }

    @Test
    @SuppressWarnings("unchecked")
    void getDetailReturnsAdjacentAndRelatedItems() {
        AcgItem first = makeItem(1L, "ANIME", 10);
        AcgItem second = makeItem(2L, "ANIME", 9);
        AcgItem third = makeItem(3L, "GAME", 9);
        AcgItem fourth = makeItem(4L, "ANIME", 8);

        when(acgItemMapper.selectById(2L)).thenReturn(second);
        when(acgItemMapper.selectList(any(LambdaQueryWrapper.class))).thenReturn(List.of(first, second, third, fourth));

        Map<String, Object> detail = acgService.getDetail(2L);

        assertNotNull(detail);
        assertEquals(2L, ((AcgItem) detail.get("item")).getId());
        assertEquals(1L, ((AcgItem) detail.get("prevItem")).getId());
        assertEquals(3L, ((AcgItem) detail.get("nextItem")).getId());

        List<AcgItem> related = (List<AcgItem>) detail.get("relatedItems");
        assertEquals(3, related.size());
        // Same category (ANIME: 1, 4) prioritized before GAME (3)
        assertEquals(1L, related.get(0).getId());
        assertEquals(4L, related.get(1).getId());
        assertEquals(3L, related.get(2).getId());
    }

    @Test
    void getDetailReturnsNullWhenMissing() {
        when(acgItemMapper.selectById(999L)).thenReturn(null);
        assertNull(acgService.getDetail(999L));
    }

    @Test
    void incrementLikeUsesAtomicSqlIncrement() {
        when(acgItemMapper.incrementLikesAndGet(5L)).thenReturn(4);

        int updated = acgService.incrementLike(5L);

        assertEquals(4, updated);
        verify(acgItemMapper).incrementLikesAndGet(5L);
        verify(acgItemMapper, never()).updateById(any(AcgItem.class));
    }

    private AcgItem makeItem(Long id, String category, int rating) {
        AcgItem item = new AcgItem();
        item.setId(id);
        item.setTitle("Work " + id);
        item.setCategory(category);
        item.setRating(rating);
        item.setStatus("COMPLETED");
        item.setIsFeatured(false);
        return item;
    }
}
