package com.nicolas.jobradar.company;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class CompanyService {
    private final CompanyRepository repository;

    public CompanyService(CompanyRepository repository) {
        this.repository = repository;
    }

    public List<CompanyResponse> findAll() {
        return repository
                .findAllByOrderByNameAsc()
                .stream()
                .map(CompanyResponse::from)
                .toList();
    }

    public CompanyResponse findById(Long id) {
        Company company = repository.findById(id)
                .orElseThrow(() -> new CompanyNotFoundException(id));
        return CompanyResponse.from(company);
    }

    @Transactional
    public CompanyResponse create(CreateCompanyRequest request) {
        if (repository.existsByAtsAndSlug(request.ats(), request.slug())) {
            throw new CompanyAlreadyExistsException(request.ats(), request.slug());
        }

        Company company = new Company(request.name().strip(), request.ats(), request.slug());
        Company saved = repository.save(company);
        return CompanyResponse.from(saved);
    }

    @Transactional
    public CompanyResponse updateStatus(Long id, boolean active) {
        Company company = repository.findById(id)
                .orElseThrow(() -> new CompanyNotFoundException(id));

        company.setActive(active);   // no save() needed: dirty checking writes the UPDATE on commit

        return CompanyResponse.from(company);
    }
}
