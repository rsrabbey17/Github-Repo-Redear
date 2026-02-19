package com.example.github_repo_reader.scheduler;

import com.example.github_repo_reader.service.BlogService;
import com.example.github_repo_reader.service.ContributorService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
@Slf4j
public class DataSyncScheduler {

    private final ContributorService contributorService;
    private final BlogService blogService;

    @Scheduled(cron = "${scheduling.cron:0 0 0 * * *}") // Default: daily at midnight
    public void syncAllData() {
        log.info("Starting scheduled data sync...");

        long startTime = System.currentTimeMillis();

        try {
            // Sync contributors
            log.info("Syncing contributors...");
            contributorService.syncContributors();

            // Sync blog contents
            log.info("Syncing blog contents...");
            blogService.syncAllBlogContents();

            long duration = System.currentTimeMillis() - startTime;
            log.info("Scheduled sync completed successfully in {} ms", duration);

        } catch (Exception e) {
            log.error("Scheduled sync failed: {}", e.getMessage(), e);
        }
    }

    @Scheduled(cron = "0 0 */6 * * *") // Every 6 hours
    public void syncContributorsOnly() {
        log.info("Starting contributor-only sync...");
        try {
            contributorService.syncContributors();
            log.info("Contributor-only sync completed");
        } catch (Exception e) {
            log.error("Contributor-only sync failed: {}", e.getMessage(), e);
        }
    }
}