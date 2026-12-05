package com.echogarden.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.echogarden.entity.AcgItem;
import com.echogarden.mapper.AcgItemMapper;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.stereotype.Service;

import java.util.*;

@Service
public class AcgService {

    private final AcgItemMapper acgItemMapper;

    public AcgService(AcgItemMapper acgItemMapper) {
        this.acgItemMapper = acgItemMapper;
    }

    public Map<String, Object> list(String category, String status) {
        LambdaQueryWrapper<AcgItem> wrapper = new LambdaQueryWrapper<AcgItem>()
                .orderByDesc(AcgItem::getIsFeatured)
                .orderByDesc(AcgItem::getRating)
                .orderByDesc(AcgItem::getCreatedAt);

        if (category != null && !category.isBlank() && !"ALL".equalsIgnoreCase(category)) {
            wrapper.eq(AcgItem::getCategory, category.trim().toUpperCase());
        }
        if (status != null && !status.isBlank() && !"ALL".equalsIgnoreCase(status)) {
            wrapper.eq(AcgItem::getStatus, status.trim().toUpperCase());
        }

        List<AcgItem> items = acgItemMapper.selectList(wrapper);
        Long total = acgItemMapper.selectCount(null);
        Long watchingCount = acgItemMapper.selectCount(
                new LambdaQueryWrapper<AcgItem>().eq(AcgItem::getStatus, "WATCHING")
        );
        Long completedCount = acgItemMapper.selectCount(
                new LambdaQueryWrapper<AcgItem>().eq(AcgItem::getStatus, "COMPLETED")
        );

        Map<String, Object> resp = new HashMap<>();
        resp.put("items", items);
        resp.put("total", total != null ? total : 0);
        resp.put("watchingCount", watchingCount != null ? watchingCount : 0);
        resp.put("completedCount", completedCount != null ? completedCount : 0);
        return resp;
    }

    @CacheEvict(value = "portalOverview", allEntries = true)
    public AcgItem create(AcgItem req) {
        if (req.getTitle() == null || req.getTitle().isBlank()) {
            throw new IllegalArgumentException("作品名称不能为空");
        }
        AcgItem item = new AcgItem();
        copyFields(item, req);
        acgItemMapper.insert(item);
        return item;
    }

    @CacheEvict(value = "portalOverview", allEntries = true)
    public AcgItem update(Long id, AcgItem req) {
        AcgItem existing = acgItemMapper.selectById(id);
        if (existing == null) {
            throw new IllegalArgumentException("记录不存在");
        }
        copyFields(existing, req);
        acgItemMapper.updateById(existing);
        return existing;
    }

    @CacheEvict(value = "portalOverview", allEntries = true)
    public void delete(Long id) {
        acgItemMapper.deleteById(id);
    }

    private void copyFields(AcgItem target, AcgItem src) {
        target.setTitle(src.getTitle().trim());
        target.setCategory(src.getCategory() != null && !src.getCategory().isBlank() ? src.getCategory().trim().toUpperCase() : "ANIME");
        target.setCoverUrl(src.getCoverUrl() != null && !src.getCoverUrl().isBlank() ? src.getCoverUrl().trim() : null);
        target.setStatus(src.getStatus() != null && !src.getStatus().isBlank() ? src.getStatus().trim().toUpperCase() : "COMPLETED");
        int rating = src.getRating() != null ? Math.max(1, Math.min(10, src.getRating())) : 8;
        target.setRating(rating);
        target.setComment(src.getComment() != null ? src.getComment().trim() : "");
        target.setTags(src.getTags() != null ? src.getTags() : new String[0]);
        target.setLinkUrl(src.getLinkUrl() != null && !src.getLinkUrl().isBlank() ? src.getLinkUrl().trim() : null);
        target.setArticleSlug(src.getArticleSlug() != null && !src.getArticleSlug().isBlank() ? src.getArticleSlug().trim() : null);
        target.setIsFeatured(Boolean.TRUE.equals(src.getIsFeatured()));
    }
}
