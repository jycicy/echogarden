package com.echogarden.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.echogarden.entity.MediaAsset;
import com.echogarden.mapper.MediaAssetMapper;
import com.echogarden.storage.MediaStorageProvider;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ArticleMediaCleanupTest {

    @Mock
    private MediaStorageProvider storageProvider;

    @Mock
    private MediaAssetMapper mediaAssetMapper;

    private MediaService mediaService;

    @BeforeEach
    void setUp() {
        mediaService = new MediaService(storageProvider, mediaAssetMapper);
    }

    @Test
    void extractImageUrlsCoversCoverMarkdownHtmlAndNotionJson() {
        String cover = "https://img.jycicy.dpdns.org/cover_abc.png";
        String md = """
                Intro
                ![diagram](https://img.jycicy.dpdns.org/diag_123.webp "title")
                <img src="/api/images/local_999.jpg" alt="local" />
                """;
        String json = "[{\"type\":\"image\",\"url\":\"https://img.jycicy.dpdns.org/notion_456.gif\"}]";

        Set<String> urls = MediaService.extractImageUrls(cover, md, json);

        assertTrue(urls.contains("https://img.jycicy.dpdns.org/cover_abc.png"));
        assertTrue(urls.contains("https://img.jycicy.dpdns.org/diag_123.webp"));
        assertTrue(urls.contains("/api/images/local_999.jpg"));
        assertTrue(urls.contains("https://img.jycicy.dpdns.org/notion_456.gif"));
        assertEquals(4, urls.size());
    }

    @Test
    @SuppressWarnings("unchecked")
    void deleteOrphanedArticleImagesDeletesAssetAndStorageWhenUnreferenced() {
        MediaAsset asset = new MediaAsset();
        asset.setId(7L);
        asset.setFileKey("20261221_deadbeef_11112222.png");
        asset.setUrl("https://img.jycicy.dpdns.org/20261221_deadbeef_11112222.png");

        when(storageProvider.publicBaseUrl()).thenReturn("https://img.jycicy.dpdns.org/");
        when(storageProvider.getStorageType()).thenReturn("r2");
        when(mediaAssetMapper.selectList(any(LambdaQueryWrapper.class))).thenReturn(List.of(asset));
        when(mediaAssetMapper.countExternalReferences(10L, asset.getUrl(), asset.getFileKey())).thenReturn(0L);

        int deleted = mediaService.deleteOrphanedArticleImages(
                10L,
                null,
                "![pic](https://img.jycicy.dpdns.org/20261221_deadbeef_11112222.png)",
                null
        );

        assertEquals(1, deleted);
        verify(mediaAssetMapper).deleteById(7L);
        verify(storageProvider).delete("20261221_deadbeef_11112222.png");
    }

    @Test
    @SuppressWarnings("unchecked")
    void deleteOrphanedArticleImagesSkipsSharedImage() {
        MediaAsset asset = new MediaAsset();
        asset.setId(8L);
        asset.setFileKey("20261221_shared_33334444.webp");
        asset.setUrl("https://img.jycicy.dpdns.org/20261221_shared_33334444.webp");

        when(storageProvider.publicBaseUrl()).thenReturn("https://img.jycicy.dpdns.org/");
        when(mediaAssetMapper.selectList(any(LambdaQueryWrapper.class))).thenReturn(List.of(asset));
        when(mediaAssetMapper.countExternalReferences(10L, asset.getUrl(), asset.getFileKey())).thenReturn(2L);

        int deleted = mediaService.deleteOrphanedArticleImages(
                10L,
                asset.getUrl(),
                null,
                null
        );

        assertEquals(0, deleted);
        verify(mediaAssetMapper, never()).deleteById(any(Long.class));
        verify(storageProvider, never()).delete(any());
    }
}
