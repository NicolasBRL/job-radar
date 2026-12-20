package com.nicolas.jobradar.collection;

import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/collections")
public class CollectionController {

    private final JobCollector collector;

    public CollectionController(JobCollector collector) {
        this.collector = collector;
    }

    @PostMapping
    public CollectionResult run() {
        return collector.collect();
    }
}
