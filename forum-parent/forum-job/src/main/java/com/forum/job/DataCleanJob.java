package com.forum.job;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

/**
 * 定时任务：清理过期数据
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class DataCleanJob {

    /**
     * 每天凌晨 2 点清理过期的操作日志 (保留 30 天)
     */
    @Scheduled(cron = "0 0 2 * * ?")
    public void cleanOperationLogs() {
        log.info("开始清理过期操作日志...");
        
        try {
            // TODO: 删除 30 天前的操作日志
            // operationLogMapper.deleteLogsOlderThan(LocalDate.now().minusDays(30));
            
            log.info("操作日志清理完成");
        } catch (Exception e) {
            log.error("清理操作日志失败", e);
        }
    }

    /**
     * 每周日凌晨 3 点清理回收站中的帖子 (保留 7 天)
     */
    @Scheduled(cron = "0 0 3 * * 0")
    public void cleanDeletedPosts() {
        log.info("开始清理回收站中的帖子...");
        
        try {
            // TODO: 永久删除 7 天前逻辑删除的帖子
            // postMapper.deletePermanentlyOlderThan(LocalDate.now().minusDays(7));
            
            log.info("回收站帖子清理完成");
        } catch (Exception e) {
            log.error("清理回收站帖子失败", e);
        }
    }
}
