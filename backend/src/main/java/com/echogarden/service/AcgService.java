package com.echogarden.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.echogarden.entity.AcgItem;
import com.echogarden.mapper.AcgItemMapper;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.cache.annotation.Caching;
import org.springframework.stereotype.Service;

import java.util.*;

@Service
public class AcgService {

    private final AcgItemMapper acgItemMapper;

    public AcgService(AcgItemMapper acgItemMapper) {
        this.acgItemMapper = acgItemMapper;
    }

    @Cacheable(
            value = "acgList",
            key = "(#category != null ? #category.trim().toUpperCase() : 'ALL') + '|' + (#status != null ? #status.trim().toUpperCase() : 'ALL')"
    )
    public Map<String, Object> list(String category, String status) {
        LambdaQueryWrapper<AcgItem> wrapper = new LambdaQueryWrapper<AcgItem>()
                .orderByDesc(AcgItem::getIsFeatured)
                .orderByDesc(AcgItem::getRating)
                .orderByDesc(AcgItem::getCreatedAt);

        String normCat = (category != null && !category.isBlank() && !"ALL".equalsIgnoreCase(category))
                ? category.trim().toUpperCase() : null;
        String normStatus = (status != null && !status.isBlank() && !"ALL".equalsIgnoreCase(status))
                ? status.trim().toUpperCase() : null;

        if (normCat != null) {
            wrapper.eq(AcgItem::getCategory, normCat);
        }
        if (normStatus != null) {
            wrapper.eq(AcgItem::getStatus, normStatus);
        }

        List<AcgItem> items = acgItemMapper.selectList(wrapper);
        long total;
        long watchingCount = 0;
        long completedCount = 0;
        if (normCat == null && normStatus == null) {
            // Avoid 3 extra COUNT(*) roundtrips when fetching the full list.
            total = items.size();
            for (AcgItem it : items) {
                if ("WATCHING".equalsIgnoreCase(it.getStatus())) watchingCount++;
                else if ("COMPLETED".equalsIgnoreCase(it.getStatus())) completedCount++;
            }
        } else {
            Long t = acgItemMapper.selectCount(null);
            Long w = acgItemMapper.selectCount(new LambdaQueryWrapper<AcgItem>().eq(AcgItem::getStatus, "WATCHING"));
            Long c = acgItemMapper.selectCount(new LambdaQueryWrapper<AcgItem>().eq(AcgItem::getStatus, "COMPLETED"));
            total = t != null ? t : 0;
            watchingCount = w != null ? w : 0;
            completedCount = c != null ? c : 0;
        }

        Map<String, Object> resp = new HashMap<>();
        resp.put("items", items);
        resp.put("total", total);
        resp.put("watchingCount", watchingCount);
        resp.put("completedCount", completedCount);
        return resp;
    }

    @Cacheable(value = "acgDetail", key = "#id", unless = "#result == null")
    public Map<String, Object> getDetail(Long id) {
        AcgItem item = acgItemMapper.selectById(id);
        if (item == null) {
            return null;
        }
        if (item.getGallery() == null) {
            item.setGallery(new String[0]);
        }
        if (item.getLikesCount() == null) {
            item.setLikesCount(0);
        }

        // Select only lightweight columns for prev/next/related navigation (skip comment TEXT & gallery arrays).
        List<AcgItem> ordered = acgItemMapper.selectList(
                new LambdaQueryWrapper<AcgItem>()
                        .select(
                                AcgItem::getId,
                                AcgItem::getTitle,
                                AcgItem::getCategory,
                                AcgItem::getCoverUrl,
                                AcgItem::getStatus,
                                AcgItem::getRating,
                                AcgItem::getIsFeatured,
                                AcgItem::getLikesCount,
                                AcgItem::getCreatedAt
                        )
                        .orderByDesc(AcgItem::getIsFeatured)
                        .orderByDesc(AcgItem::getRating)
                        .orderByDesc(AcgItem::getCreatedAt)
        );
        if (ordered == null) {
            ordered = Collections.emptyList();
        }

        AcgItem prevItem = null;
        AcgItem nextItem = null;
        int idx = -1;
        for (int i = 0; i < ordered.size(); i++) {
            if (Objects.equals(ordered.get(i).getId(), id)) {
                idx = i;
                break;
            }
        }
        if (idx > 0) {
            prevItem = ordered.get(idx - 1);
        }
        if (idx >= 0 && idx < ordered.size() - 1) {
            nextItem = ordered.get(idx + 1);
        }

        List<AcgItem> related = new ArrayList<>();
        for (AcgItem candidate : ordered) {
            if (Objects.equals(candidate.getId(), id)) continue;
            if (Objects.equals(candidate.getCategory(), item.getCategory())) {
                related.add(candidate);
                if (related.size() >= 4) break;
            }
        }
        if (related.size() < 4) {
            for (AcgItem candidate : ordered) {
                if (Objects.equals(candidate.getId(), id)) continue;
                if (Objects.equals(candidate.getCategory(), item.getCategory())) continue;
                related.add(candidate);
                if (related.size() >= 4) break;
            }
        }

        Map<String, Object> resp = new LinkedHashMap<>();
        resp.put("item", item);
        resp.put("prevItem", prevItem);
        resp.put("nextItem", nextItem);
        resp.put("relatedItems", related);
        return resp;
    }

    @Caching(evict = {
            @CacheEvict(value = "portalOverview", allEntries = true),
            @CacheEvict(value = "acgList", allEntries = true),
            @CacheEvict(value = "acgDetail", key = "#id")
    })
    public int incrementLike(Long id) {
        Integer nextLikes = acgItemMapper.incrementLikesAndGet(id);
        if (nextLikes == null) {
            throw new IllegalArgumentException("记录不存在");
        }
        return nextLikes;
    }

    @Caching(evict = {
            @CacheEvict(value = "portalOverview", allEntries = true),
            @CacheEvict(value = "acgList", allEntries = true),
            @CacheEvict(value = "acgDetail", allEntries = true)
    })
    public AcgItem create(AcgItem req) {
        if (req == null || req.getTitle() == null || req.getTitle().isBlank()) {
            throw new IllegalArgumentException("作品名称不能为空");
        }
        AcgItem item = new AcgItem();
        copyFields(item, req);
        if (item.getLikesCount() == null) {
            item.setLikesCount(0);
        }
        acgItemMapper.insert(item);
        return item;
    }

    @Caching(evict = {
            @CacheEvict(value = "portalOverview", allEntries = true),
            @CacheEvict(value = "acgList", allEntries = true),
            @CacheEvict(value = "acgDetail", allEntries = true)
    })
    public AcgItem update(Long id, AcgItem req) {
        if (req == null || req.getTitle() == null || req.getTitle().isBlank()) {
            throw new IllegalArgumentException("作品名称不能为空");
        }
        AcgItem existing = acgItemMapper.selectById(id);
        if (existing == null) {
            throw new IllegalArgumentException("记录不存在");
        }
        Integer preservedLikes = existing.getLikesCount() != null ? existing.getLikesCount() : 0;
        copyFields(existing, req);
        existing.setLikesCount(preservedLikes);
        acgItemMapper.updateById(existing);
        return existing;
    }

    @Caching(evict = {
            @CacheEvict(value = "portalOverview", allEntries = true),
            @CacheEvict(value = "acgList", allEntries = true),
            @CacheEvict(value = "acgDetail", allEntries = true)
    })
    public void delete(Long id) {
        acgItemMapper.deleteById(id);
    }

    private String[] sanitizeGallery(String[] rawGallery) {
        if (rawGallery == null || rawGallery.length == 0) {
            return new String[0];
        }
        LinkedHashSet<String> deduped = new LinkedHashSet<>();
        for (String url : rawGallery) {
            if (url == null) continue;
            String trimmed = url.trim();
            if (!trimmed.isEmpty()) {
                deduped.add(trimmed);
            }
        }
        return deduped.toArray(new String[0]);
    }

    private void copyFields(AcgItem target, AcgItem src) {
        target.setTitle(src.getTitle().trim());
        target.setCategory(src.getCategory() != null && !src.getCategory().isBlank() ? src.getCategory().trim().toUpperCase() : "ANIME");
        target.setCoverUrl(src.getCoverUrl() != null && !src.getCoverUrl().isBlank() ? src.getCoverUrl().trim() : null);
        target.setGallery(sanitizeGallery(src.getGallery()));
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
