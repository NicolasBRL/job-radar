package com.nicolas.jobradar.collection;

import com.nicolas.jobradar.company.Ats;
import com.nicolas.jobradar.posting.CollectedPosting;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;
import org.springframework.web.util.HtmlUtils;

import java.time.Instant;
import java.util.List;
import java.util.stream.Collectors;
import java.util.stream.Stream;

@Component
public class AshbyClient implements JobBoardClient {

    private final RestClient restClient;

    public AshbyClient(RestClient.Builder builder,
                       @Value("${job-radar.ashby.base-url}") String baseUrl) {
        this.restClient = builder.baseUrl(baseUrl).build();
    }

    @Override
    public Ats ats() {
        return Ats.ASHBY;
    }

    @Override
    public List<CollectedPosting> fetchPostings(String slug) {
        AshbyJobsResponse response = restClient.get()
                .uri("/{slug}", slug)
                .retrieve()
                .body(AshbyJobsResponse.class);

        return response.jobs().stream()
                .map(this::toCollectedPosting)
                .toList();
    }

    private CollectedPosting toCollectedPosting(AshbyJobsResponse.Job job) {
        return new CollectedPosting(
                job.id(),
                job.title().strip(),
                allLocations(job),
                job.jobUrl(),
                job.descriptionHtml(),
                job.publishedAt()
        );
    }

    private String allLocations(AshbyJobsResponse.Job job) {
        return Stream.concat(
                        Stream.of(job.location()),
                        job.secondaryLocations().stream()
                                .map(AshbyJobsResponse.SecondaryLocation::location))
                .collect(Collectors.joining("; "));
    }
}
