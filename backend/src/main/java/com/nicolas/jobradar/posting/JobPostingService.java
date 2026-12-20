package com.nicolas.jobradar.posting;

import com.nicolas.jobradar.company.Company;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.List;
import java.util.Optional;

@Service
public class JobPostingService {
    private final JobPostingRepository repository;

    public JobPostingService(JobPostingRepository repository) {
        this.repository = repository;
    }

    @Transactional
    public int saveAll(Company company, List<CollectedPosting> postings) {
        Instant seenAt = Instant.now();
        int created = 0;

        for (CollectedPosting posting : postings) {
            Optional<JobPosting> existing = repository.findByCompanyAndExternalId(company, posting.externalId());

            if (existing.isPresent()) {
                existing.get().refresh(posting, seenAt);
            } else {
                JobPosting jobPosting = new JobPosting(company, posting.externalId(), seenAt);
                jobPosting.refresh(posting, seenAt);
                repository.save(jobPosting);
                created++;
            }
        }

        return created;
    }
}
