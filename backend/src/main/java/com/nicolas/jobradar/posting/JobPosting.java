package com.nicolas.jobradar.posting;

import com.nicolas.jobradar.company.Company;
import jakarta.persistence.*;

import java.time.Instant;

@Entity
public class JobPosting {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    private Company company;

    @Column(nullable = false, length = 100)
    private String externalId;

    @Column(nullable = false, length = 255)
    private String title;

    @Column(nullable = false)
    private String location;

    @Column(nullable = false)
    private String url;

    @Column(nullable = false)
    private String description;

    private Instant publishedAt;

    @Column(nullable = false)
    private Instant firstSeenAt;

    @Column(nullable = false)
    private Instant lastSeenAt;

    protected JobPosting() {
    }

    public JobPosting(Company company, String externalId, Instant seenAt) {
        this.company = company;
        this.externalId = externalId;
        this.firstSeenAt = seenAt;
    }

    public void refresh(CollectedPosting posting, Instant seenAt) {
        this.title = posting.title();
        this.location = posting.location();
        this.url = posting.url();
        this.description = posting.description();
        this.publishedAt = posting.publishedAt();
        this.lastSeenAt = seenAt;
    }

    public Long getId() {
        return id;
    }

    public Company getCompany() {
        return company;
    }

    public String getExternalId() {
        return externalId;
    }

    public String getTitle() {
        return title;
    }

    public String getLocation() {
        return location;
    }

    public String getUrl() {
        return url;
    }

    public String getDescription() {
        return description;
    }

    public Instant getPublishedAt() {
        return publishedAt;
    }

    public Instant getFirstSeenAt() {
        return firstSeenAt;
    }

    public Instant getLastSeenAt() {
        return lastSeenAt;
    }
}
