package com.nicolas.jobradar.company;

public class CompanyAlreadyExistsException extends RuntimeException {
    public CompanyAlreadyExistsException(Ats ats, String slug) {
        super("Company " + ats + "/" + slug + " already exists");
    }
}
