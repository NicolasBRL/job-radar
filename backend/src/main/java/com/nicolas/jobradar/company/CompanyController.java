package com.nicolas.jobradar.company;

import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.net.URI;
import java.util.List;

@RestController
@RequestMapping("/api/companies")
public class CompanyController {
    private final CompanyService companyService;

    public CompanyController(CompanyService companyService) {
        this.companyService = companyService;
    }

    @GetMapping
    public List<CompanyResponse> findAll() {
        return companyService.findAll();
    }

    @GetMapping("/{id}")
    public CompanyResponse findById(@PathVariable Long id) {
        return companyService.findById(id);
    }

    @PostMapping()
    public ResponseEntity<CompanyResponse> store(@Valid @RequestBody CreateCompanyRequest request) {
        CompanyResponse created = companyService.create(request);
        URI location = URI.create("/api/companies/" + created.id());
        return ResponseEntity.created(location).body(created);
    }

    @PatchMapping("/{id}")
    public CompanyResponse updateStatus(@PathVariable Long id, @Valid @RequestBody UpdateCompanyStatusRequest request) {
        return companyService.updateStatus(id, request.active());
    }
}
