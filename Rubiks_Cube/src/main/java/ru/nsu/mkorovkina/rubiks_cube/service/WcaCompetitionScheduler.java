package ru.nsu.mkorovkina.rubiks_cube.service;

import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.context.event.ApplicationReadyEvent;
import org.springframework.context.event.EventListener;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

/**
 * Компонент для автоматической синхронизации соревнований по спидкубингу.
 * Запускает обновление данных при старте приложения и ежедневно по расписанию.
 */
@Slf4j
@Component
public class WcaCompetitionScheduler {
    private final WcaCompetitionService wcaCompetitionService;

    public WcaCompetitionScheduler(WcaCompetitionService wcaCompetitionService) {
        this.wcaCompetitionService = wcaCompetitionService;
    }

    /**
     * Запускает ежедневную синхронизацию соревнований в 01:00
     * по часовому поясу, используемому планировщиком.
     */
    @Scheduled(cron = "0 0 1 * * *")
    public void scheduledSync() {
        runSafely();
    }

    /**
     * Запускает синхронизацию соревнований после готовности приложения.
     */
    @EventListener(ApplicationReadyEvent.class)
    public void syncOnStartup() {
        runSafely();
    }

    /**
     * Выполняет синхронизацию соревнований.
     * Перехватывает и записывает ошибки, предотвращая их распространение
     * в обработчики запуска и планировщика.
     */
    private void runSafely() {
        try {
            wcaCompetitionService.syncUpcoming();
        } catch (Exception e) {
            log.debug("Ошибка синхронизации соревнований: {}", e.getMessage());
        }
    }
}
