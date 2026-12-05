package com.echogarden.config;

import com.echogarden.service.NotionSyncService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

@Component
@ConditionalOnProperty(name = "notion.auto-sync", havingValue = "true")
public class ScheduledSyncConfig {

    private static final Logger log = LoggerFactory.getLogger(ScheduledSyncConfig.class);

    private final NotionSyncService notionSyncService;

    public ScheduledSyncConfig(NotionSyncService notionSyncService) {
        this.notionSyncService = notionSyncService;
    }

    /**
     * 当开启 notion.auto-sync=true 时，定时自动同步 Notion 数据
     */
    @Scheduled(fixedDelayString = "${notion.sync-interval:600000}")
    public void syncNotionScheduled() {
        log.info("Starting scheduled Notion sync...");
        try {
            var result = notionSyncService.sync();
            log.info("Scheduled sync completed - created: {}, updated: {}, skipped: {}",
                    result.get("created"), result.get("updated"), result.get("skipped"));
        } catch (Exception e) {
            log.error("Scheduled sync failed: {}", e.getMessage());
        }
    }
}
