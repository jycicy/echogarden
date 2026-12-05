package com.echogarden.service;

import com.echogarden.entity.SiteSetting;
import com.echogarden.mapper.SiteSettingMapper;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;

import java.time.OffsetDateTime;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@Service
public class SiteSettingService {

    private static final Map<String, String> DEFAULTS = new LinkedHashMap<>();

    static {
        DEFAULTS.put("siteTitle", "EchoGarden");
        DEFAULTS.put("siteSubtitle", "把想法种进土里，等它长出回声。");
        DEFAULTS.put("authorName", "jycicy");
        DEFAULTS.put("authorRole", "全栈工程师 · AI 架构探索者");
        DEFAULTS.put("authorBio", "“把想法种进土里，等它长出回声。在系统架构、算法与真实世界的缝隙中播种探索。”");
        DEFAULTS.put("authorAvatar", "/avatar.jpg");
        DEFAULTS.put("githubUrl", "https://github.com/jycicy");
        DEFAULTS.put("email", "jycicy412@163.com");
        DEFAULTS.put("wechatQrUrl", "");
        DEFAULTS.put("alipayQrUrl", "");
    }

    private final SiteSettingMapper siteSettingMapper;

    public SiteSettingService(SiteSettingMapper siteSettingMapper) {
        this.siteSettingMapper = siteSettingMapper;
    }

    @Cacheable("siteSettings")
    public Map<String, String> getAllSettings() {
        Map<String, String> result = new LinkedHashMap<>(DEFAULTS);
        List<SiteSetting> rows = siteSettingMapper.selectList(null);
        for (SiteSetting row : rows) {
            if (row.getSettingKey() != null && row.getSettingValue() != null) {
                result.put(row.getSettingKey(), row.getSettingValue());
            }
        }
        return result;
    }

    @CacheEvict(value = "siteSettings", allEntries = true)
    public Map<String, String> updateSettings(Map<String, String> payload) {
        if (payload == null) {
            return getAllSettings();
        }
        OffsetDateTime now = OffsetDateTime.now();
        for (Map.Entry<String, String> entry : payload.entrySet()) {
            String key = entry.getKey();
            if (!DEFAULTS.containsKey(key)) {
                continue;
            }
            String value = entry.getValue() != null ? entry.getValue().trim() : "";
            SiteSetting existing = siteSettingMapper.selectById(key);
            if (existing == null) {
                siteSettingMapper.insert(new SiteSetting(key, value, now));
            } else {
                existing.setSettingValue(value);
                existing.setUpdatedAt(now);
                siteSettingMapper.updateById(existing);
            }
        }
        return getAllSettings();
    }
}
