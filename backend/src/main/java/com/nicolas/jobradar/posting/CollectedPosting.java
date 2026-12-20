package com.nicolas.jobradar.posting;

import java.time.Instant;

public record CollectedPosting(String externalId, String title, String location, String url, String description,
                               Instant publishedAt) {
}
