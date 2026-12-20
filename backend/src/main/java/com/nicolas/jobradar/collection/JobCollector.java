package com.nicolas.jobradar.collection;

import com.nicolas.jobradar.company.Ats;
import com.nicolas.jobradar.company.Company;
import com.nicolas.jobradar.company.CompanyRepository;
import com.nicolas.jobradar.posting.CollectedPosting;
import com.nicolas.jobradar.posting.JobPostingService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClientException;

import java.util.ArrayList;
import java.util.List;

@Service
public class JobCollector {
    private static final Logger log = LoggerFactory.getLogger(JobCollector.class);

    private final CompanyRepository companyRepository;
    private final GreenhouseClient greenhouseClient;
    private final JobPostingService jobPostingService;

    public JobCollector(CompanyRepository companyRepository,
                        GreenhouseClient greenhouseClient,
                        JobPostingService jobPostingService) {
        this.companyRepository = companyRepository;
        this.greenhouseClient = greenhouseClient;
        this.jobPostingService = jobPostingService;
    }

    public CollectionResult collect() {
        List<Company> companies = companyRepository.findAllByActiveTrueAndAts(Ats.GREENHOUSE);
        int matching = 0;
        int created = 0;
        List<String> failures = new ArrayList<>();

        for (Company company : companies) {
            try {
                List<CollectedPosting> postings = greenhouseClient.fetchPostings(company.getSlug()).stream()
                        .filter(posting -> LocationFilter.isInScope(posting.location()))
                        .toList();

                matching += postings.size();
                created += jobPostingService.saveAll(company, postings);
            } catch (RestClientException e) {
                log.warn("Import failed for {}", company.getSlug(), e);
                failures.add(company.getSlug());
            }
        }

        return new CollectionResult(companies.size(), matching, created, failures);
    }
}
