package com.nicolas.jobradar.collection;


import java.util.Arrays;
import java.util.List;
import java.util.Locale;

public final class LocationFilter {
    private static final List<String> PLACES = List.of("toronto", "mississauga", "markham", "vaughan", "brampton", "richmond hill", "oakville");

    private LocationFilter() {
    }

    public static boolean isInScope(String location) {
        if (location == null) {
            return false;
        }

        String text = location.toLowerCase(Locale.ROOT);
        return PLACES.stream().anyMatch(text::contains)
                || ((text.contains("canada") || text.contains("ontario"))
                    && (text.contains("remote") || text.contains("distributed")))
                || Arrays.stream(text.split(";"))
                .map(String::strip)
                .anyMatch(tag -> tag.equals("canada"));
    }

}
