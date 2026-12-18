package com.nicolas.jobradar.web;

import com.nicolas.jobradar.company.CompanyAlreadyExistsException;
import com.nicolas.jobradar.company.CompanyNotFoundException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

@RestControllerAdvice
public class ApiExceptionHandler {

    @ExceptionHandler(CompanyNotFoundException.class)
    ProblemDetail handleNotFound(CompanyNotFoundException e) {
        return ProblemDetail.forStatusAndDetail(HttpStatus.NOT_FOUND, e.getMessage());
    }

    @ExceptionHandler(CompanyAlreadyExistsException.class)
    ProblemDetail handleAlreadyExists(CompanyAlreadyExistsException e) {
        return ProblemDetail.forStatusAndDetail(HttpStatus.CONFLICT, e.getMessage());
    }
}
