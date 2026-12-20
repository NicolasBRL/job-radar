package com.nicolas.jobradar.company;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public record CreateCompanyRequest(
        @NotBlank @Size(max = 150) String name,
        @NotNull Ats ats,
        @NotBlank @Size(max = 100) @Pattern(regexp = "^[a-z0-9-]+$") String slug) {
}
