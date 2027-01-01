package com.nicolas.jobradar.collection;

import com.nicolas.jobradar.posting.CollectedPosting;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.restclient.test.autoconfigure.RestClientTest;
import org.springframework.core.io.ClassPathResource;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.test.web.client.MockRestServiceServer;
import org.springframework.web.client.RestClientException;

import java.time.Instant;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.requestTo;
import static org.springframework.test.web.client.response.MockRestResponseCreators.withStatus;
import static org.springframework.test.web.client.response.MockRestResponseCreators.withSuccess;

@RestClientTest(LeverClient.class)
class LeverClientTest {

    private static final String URL = "https://api.lever.co/v0/postings/acme?mode=json";

    @Autowired
    private LeverClient client;

    @Autowired
    private MockRestServiceServer server;

    @Test
    void returnsPostingsWhenBoardExists() {
        server.expect(requestTo(URL))
                .andRespond(withSuccess(new ClassPathResource("lever/postings.json"), MediaType.APPLICATION_JSON));

        List<CollectedPosting> postings = client.fetchPostings("acme");

        assertThat(postings).hasSize(2);
        assertThat(postings.get(0)).isEqualTo(new CollectedPosting(
                "l-1",
                "Backend Developer",
                "Toronto, ON; Dallas, TX",
                "https://example.com/jobs/l-1",
                "<p>Hello</p><h3>Requirements</h3><ul><li>Java</li></ul><p>Benefits</p>",
                Instant.parse("2026-12-01T14:00:00Z")));
        assertThat(postings.get(1).description()).isEqualTo("<p>SQL</p>");
    }

    @Test
    void throwsWhenBoardDoesNotExist() {
        server.expect(requestTo(URL))
                .andRespond(withStatus(HttpStatus.NOT_FOUND));

        assertThatThrownBy(() -> client.fetchPostings("acme"))
                .isInstanceOf(RestClientException.class);
    }
}
