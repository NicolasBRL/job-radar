package com.nicolas.jobradar.collection;

import com.nicolas.jobradar.company.Ats;
import com.nicolas.jobradar.posting.CollectedPosting;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;
import org.springframework.web.util.HtmlUtils;

import java.util.List;

@Component
public class GreenhouseClient implements JobBoardClient {

    private final RestClient restClient;

    public GreenhouseClient(RestClient.Builder builder,
                            @Value("${job-radar.greenhouse.base-url}") String baseUrl) {
        this.restClient = builder.baseUrl(baseUrl).build();
    }

    @Override
    public Ats ats() {
        return Ats.GREENHOUSE;
    }

    @Override
    public List<CollectedPosting> fetchPostings(String slug) {
        GreenhouseJobsResponse response = restClient.get()
                .uri("/{slug}/jobs?content=true", slug)
                .retrieve()
                .body(GreenhouseJobsResponse.class);

        return response.jobs().stream()
                .map(this::toCollectedPosting)
                .toList();
    }

    private CollectedPosting toCollectedPosting(GreenhouseJobsResponse.Job job) {
        return new CollectedPosting(
                String.valueOf(job.id()),
                job.title().strip(),
                job.location().name(),
                job.absoluteUrl(),
                HtmlUtils.htmlUnescape(job.content()),
                job.firstPublished() == null ? null : job.firstPublished().toInstant()
        );
    }
}
