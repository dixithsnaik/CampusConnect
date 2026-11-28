package com.campusconnect.controllers.auth;

import static org.junit.jupiter.api.Assertions.assertEquals;

import com.campusconnect.exceptions.DuplicateAccountException;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.http.ResponseEntity;

class AuthExceptionHandlerTest {

    @Test
    void duplicateAccountReturnsConflictProblemDetail() {
        AuthExceptionHandler handler = new AuthExceptionHandler();

        ResponseEntity<ProblemDetail> response =
                handler.handleDuplicateAccount(new DuplicateAccountException("Email is already registered"));

        assertEquals(HttpStatus.CONFLICT, response.getStatusCode());
        assertEquals("Account already exists", response.getBody().getTitle());
        assertEquals("Email is already registered", response.getBody().getDetail());
    }
}
