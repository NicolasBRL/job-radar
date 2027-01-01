package com.nicolas.jobradar.collection;

import com.nicolas.jobradar.company.Ats;
import com.nicolas.jobradar.posting.CollectedPosting;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;

import java.time.Instant;
import java.util.List;
import java.util.stream.Collectors;

@Component
public class LeverClient implements JobBoardClient {

    private final RestClient restClient;

    public LeverClient(RestClient.Builder builder,
                       @Value("${job-radar.lever.base-url}") String baseUrl) {
        this.restClient = builder.baseUrl(baseUrl).build();
    }

    @Override
    public Ats ats() {
        return Ats.LEVER;
    }

    @Override
    public List<CollectedPosting> fetchPostings(String slug) {
        List<LeverPosting> response = restClient.get()
                .uri("/{slug}?mode=json", slug)
                .retrieve()
                .body(new ParameterizedTypeReference<List<LeverPosting>>() {});

        return response.stream()
                .map(this::toCollectedPosting)
                .toList();
    }

    private CollectedPosting toCollectedPosting(LeverPosting posting) {
        return new CollectedPosting(
                posting.id(),
                posting.text().strip(),
                allLocations(posting),
                posting.hostedUrl(),
                fullDescription(posting),
                Instant.ofEpochMilli(posting.createdAt())
        );
    }

    private String allLocations(LeverPosting posting) {
        return String.join("; ", posting.categories().allLocations());
    }

    private String fullDescription(LeverPosting posting) {
        String sections = posting.lists().stream()
                .map(section -> "<h3>" + section.text() + "</h3><ul>" + section.content() + "</ul>")
                .collect(Collectors.joining());

        return posting.description() + sections + posting.additional();
    }

}
