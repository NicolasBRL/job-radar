package com.nicolas.jobradar.company;

import jakarta.validation.constraints.NotNull;

public record UpdateCompanyStatusRequest(
        @NotNull Boolean active
) {
}
