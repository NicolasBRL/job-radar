package com.nicolas.jobradar.collection;

import java.util.List;

public record LeverPosting(
        String id,
        String text,
        Categories categories,
        String hostedUrl,
        String description,
        List<Section> lists,
        String additional,
        long createdAt

) {
    public record Categories (List<String> allLocations) {

    }

    public record Section (String text, String content) {}
}
