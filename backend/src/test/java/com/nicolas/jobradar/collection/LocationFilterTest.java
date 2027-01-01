package com.nicolas.jobradar.collection;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import static org.assertj.core.api.Assertions.assertThat;

class LocationFilterTest {

    @ParameterizedTest
    @ValueSource(strings = {
            "Toronto, Ontario, Canada",
            "Remote Canada",
            "Canada",
            "New York, NY; Canada",
            "NYC, SSF, TORONTO",
            "Markham, ON",
            "Ontario - Remote",
            "Distributed - Canada"
    })
    void acceptsLocationInScope(String location) {
        assertThat(LocationFilter.isInScope(location)).isTrue();
    }

    @ParameterizedTest
    @ValueSource(strings = {
            "Calgary, Alberta, Canada",
            "Montreal, Canada",
            "Remote US",
            "San Francisco, CA",
            "Ottawa, Ontario"
    })
    void rejectsLocationOutOfScope(String location) {
        assertThat(LocationFilter.isInScope(location)).isFalse();
    }

    @Test
    void rejectsMissingLocation() {
        assertThat(LocationFilter.isInScope(null)).isFalse();
    }
}
