package com.nicolas.jobradar.posting;

import com.nicolas.jobradar.company.Company;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface JobPostingRepository extends JpaRepository<JobPosting, Long> {
    Optional<JobPosting> findByCompanyAndExternalId(Company company, String externalId);
}
