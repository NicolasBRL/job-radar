package com.nicolas.jobradar.company;

import jakarta.persistence.*;

import java.time.Instant;

@Entity
public class Company {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 150)
    private String name;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private Ats ats;

    @Column(nullable = false, length = 100)
    private String slug;

    @Column(nullable = false)
    private boolean active;


    @Column(nullable = false, updatable = false)
    private Instant createdAt;

    protected Company() {
    } // required by JPA

    public Company(String name, Ats ats, String slug) {
        this.name = name;
        this.ats = ats;
        this.slug = slug;
        this.active = true;
        this.createdAt = Instant.now();
    }

    public void setActive(boolean active) {
        this.active = active;
    }

    public String getName() {
        return name;
    }

    public Long getId() {
        return id;
    }

    public Ats getAts() {
        return ats;
    }

    public String getSlug() {
        return slug;
    }

    public boolean isActive() {
        return active;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }
}
