package com.nicolas.jobradar.company;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface CompanyRepository extends JpaRepository<Company, Long> {
    List<Company> findAllByOrderByNameAsc();

    boolean existsByAtsAndSlug(Ats ats, String slug);

    List<Company> findAllByActiveTrueAndAts(Ats ats);
}

