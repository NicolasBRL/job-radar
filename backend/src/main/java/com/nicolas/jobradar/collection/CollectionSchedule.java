package com.nicolas.jobradar.collection;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

@Component
public class CollectionSchedule {

    private final JobCollector collector;
    private static final Logger log = LoggerFactory.getLogger(CollectionSchedule.class);

    public CollectionSchedule(JobCollector collector) {
        this.collector = collector;
    }

    @Scheduled(cron = "${job-radar.collection.cron}", zone = "America/Toronto")
    public void collectDaily() {
        CollectionResult result = collector.collect();
        log.info("Daily collection: {}", result);
    }
}
