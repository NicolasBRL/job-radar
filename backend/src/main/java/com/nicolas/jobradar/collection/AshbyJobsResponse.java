package com.nicolas.jobradar.collection;

import java.time.Instant;
import java.util.List;

public record AshbyJobsResponse(List<Job> jobs) {
    public record Job(
            String id,
            String title,
            String location,
            List<SecondaryLocation> secondaryLocations,
            String descriptionHtml,
            String jobUrl,
            Instant publishedAt
    ) {
    }

    public record SecondaryLocation(String location) {}
}
