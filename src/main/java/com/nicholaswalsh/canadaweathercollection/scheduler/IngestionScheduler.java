package com.nicholaswalsh.canadaweathercollection.scheduler;

import com.nicholaswalsh.canadaweathercollection.service.IngestionService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

@Component
public class IngestionScheduler {

    private static final Logger log = LoggerFactory.getLogger(IngestionScheduler.class);

    private final IngestionService service;

    public IngestionScheduler(final IngestionService service) {
        this.service = service;
    }

    @Scheduled(fixedDelayString = "${ingestion.interval}")
    public void run() {
        try {
            service.ingest();
        }
        catch (Exception e) {
            log.error("Ingestion failed", e);
        }
    }
}
