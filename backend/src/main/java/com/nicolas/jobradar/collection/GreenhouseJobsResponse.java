package com.nicolas.jobradar.collection;

import com.fasterxml.jackson.annotation.JsonProperty;

import java.time.OffsetDateTime;
import java.util.List;

public record GreenhouseJobsResponse(List<Job> jobs) {
    public record Job(
            long id,
            String title,
            Location location,
            String content,
            @JsonProperty("absolute_url") String absoluteUrl,
            @JsonProperty("first_published") OffsetDateTime firstPublished
    ) {
    }

    public record Location(String name) {
    }
}
