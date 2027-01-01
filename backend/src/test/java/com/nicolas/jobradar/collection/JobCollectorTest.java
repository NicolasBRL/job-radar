package com.nicolas.jobradar.collection;

import com.nicolas.jobradar.TestcontainersConfiguration;
import com.nicolas.jobradar.company.Ats;
import com.nicolas.jobradar.company.Company;
import com.nicolas.jobradar.company.CompanyRepository;
import com.nicolas.jobradar.posting.CollectedPosting;
import com.nicolas.jobradar.posting.JobPosting;
import com.nicolas.jobradar.posting.JobPostingRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.web.client.ResourceAccessException;

import java.time.Instant;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.when;

@Import(TestcontainersConfiguration.class)
@SpringBootTest
class JobCollectorTest {

    @Autowired
    private JobCollector jobCollector;

    @Autowired
    private CompanyRepository companyRepository;

    @Autowired
    private JobPostingRepository jobPostingRepository;

    @MockitoBean
    private GreenhouseClient greenhouseClient;

    @MockitoBean
    private AshbyClient ashbyClient;

    @MockitoBean
    private LeverClient leverClient;

    @BeforeEach
    void cleanTables() {
        // Postings first: they reference companies.
        jobPostingRepository.deleteAll();
        companyRepository.deleteAll();
    }

    @BeforeEach
    void assignBoards() {
        when(greenhouseClient.ats()).thenReturn(Ats.GREENHOUSE);
        when(ashbyClient.ats()).thenReturn(Ats.ASHBY);
        when(leverClient.ats()).thenReturn(Ats.LEVER);
    }

    private void givenCompany(String slug) {
        companyRepository.save(new Company(slug, Ats.GREENHOUSE, slug));
    }

    private CollectedPosting posting(String id, String title, String location) {
        return new CollectedPosting(id, title, location,
                "https://example.com/jobs/" + id, "<p>Description</p>", null);
    }

    @Test
    void savesOnlyPostingsInScope() {
        givenCompany("acme");
        when(greenhouseClient.fetchPostings("acme")).thenReturn(List.of(
                posting("1", "Dev", "Calgary, Alberta, Canada"),
                posting("2", "Dev", "Toronto")));

        CollectionResult result = jobCollector.collect();

        assertThat(result).isEqualTo(new CollectionResult(1, 1, 1, List.of()));
        assertThat(jobPostingRepository.findAll())
                .extracting(JobPosting::getExternalId)
                .containsExactly("2");
    }

    @Test
    void keepsPostingsWithSameTitleWhenIdsDiffer() {
        givenCompany("acme");
        when(greenhouseClient.fetchPostings("acme")).thenReturn(List.of(
                posting("1", "Dev", "Toronto"),
                posting("2", "Dev", "Toronto")));

        assertThat(jobCollector.collect()).isEqualTo(new CollectionResult(1, 2, 2, List.of()));
    }

    @Test
    void updatesPostingWhenCollectedAgain() {
        givenCompany("acme");
        when(greenhouseClient.fetchPostings("acme"))
                .thenReturn(List.of(posting("1", "Dev", "Toronto")))
                .thenReturn(List.of(posting("1", "Senior Dev", "Toronto")));

        jobCollector.collect();
        // Read back from the database: Postgres rounds to the microsecond.
        Instant firstSeenAt = jobPostingRepository.findAll().getFirst().getFirstSeenAt();

        CollectionResult second = jobCollector.collect();

        assertThat(second).isEqualTo(new CollectionResult(1, 1, 0, List.of()));
        assertThat(jobPostingRepository.findAll()).singleElement().satisfies(saved -> {
            assertThat(saved.getTitle()).isEqualTo("Senior Dev");
            assertThat(saved.getFirstSeenAt()).isEqualTo(firstSeenAt);
            assertThat(saved.getLastSeenAt()).isAfter(firstSeenAt);
        });
    }

    @Test
    void continuesWhenOneBoardFails() {
        givenCompany("broken");
        givenCompany("acme");
        when(greenhouseClient.fetchPostings("broken")).thenThrow(new ResourceAccessException("timeout"));
        when(greenhouseClient.fetchPostings("acme")).thenReturn(List.of(posting("1", "Dev", "Toronto")));

        assertThat(jobCollector.collect()).isEqualTo(new CollectionResult(2, 1, 1, List.of("broken")));
    }

    @Test
    void readsEachCompanyOnItsOwnBoard() {
        companyRepository.save(new Company("acme", Ats.GREENHOUSE, "acme"));
        companyRepository.save(new Company("globex", Ats.ASHBY, "globex"));
        companyRepository.save(new Company("initech", Ats.LEVER, "initech"));
        // Same id on purpose: uniqueness is per company.
        List<CollectedPosting> postings = List.of(posting("1", "Dev", "Toronto"));
        when(greenhouseClient.fetchPostings("acme")).thenReturn(postings);
        when(ashbyClient.fetchPostings("globex")).thenReturn(postings);
        when(leverClient.fetchPostings("initech")).thenReturn(postings);

        assertThat(jobCollector.collect()).isEqualTo(new CollectionResult(3, 3, 3, List.of()));
    }

    @Test
    void ignoresInactiveCompanies() {
        Company acme = new Company("acme", Ats.GREENHOUSE, "acme");
        acme.setActive(false);
        companyRepository.save(acme);

        assertThat(jobCollector.collect()).isEqualTo(new CollectionResult(0, 0, 0, List.of()));
    }
}
