package com.nicolas.jobradar.company;

import java.time.Instant;

public record CompanyResponse(Long id, String name, Ats ats, String slug, boolean active, Instant createdAt) {
    static CompanyResponse from(Company company) {
        return new CompanyResponse(
                company.getId(),
                company.getName(),
                company.getAts(),
                company.getSlug(),
                company.isActive(),
                company.getCreatedAt()
        );
    }
}
