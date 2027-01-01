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

@RestClientTest(AshbyClient.class)
class AshbyClientTest {

    private static final String URL = "https://api.ashbyhq.com/posting-api/job-board/acme";

    @Autowired
    private AshbyClient client;

    @Autowired
    private MockRestServiceServer server;

    @Test
    void returnsPostingsWhenBoardExists() {
        server.expect(requestTo(URL))
                .andRespond(withSuccess(new ClassPathResource("ashby/jobs.json"), MediaType.APPLICATION_JSON));

        List<CollectedPosting> postings = client.fetchPostings("acme");

        assertThat(postings).hasSize(2);
        assertThat(postings.get(0)).isEqualTo(new CollectedPosting(
                "a-1",
                "Backend Developer",
                "London; Toronto; Paris",
                "https://example.com/jobs/a-1",
                "<p>Java &amp; Spring</p>",
                Instant.parse("2026-12-01T14:00:00Z")));
        assertThat(postings.get(1).publishedAt()).isNull();
    }

    @Test
    void throwsWhenBoardDoesNotExist() {
        server.expect(requestTo(URL))
                .andRespond(withStatus(HttpStatus.NOT_FOUND));

        assertThatThrownBy(() -> client.fetchPostings("acme"))
                .isInstanceOf(RestClientException.class);
    }
}
