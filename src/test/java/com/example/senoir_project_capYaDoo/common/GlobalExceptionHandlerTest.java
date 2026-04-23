package com.example.senoir_project_capYaDoo.common;

import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.AccessDeniedException;

import java.util.Map;
import java.util.NoSuchElementException;

import static org.junit.jupiter.api.Assertions.*;

class GlobalExceptionHandlerTest {

    private final GlobalExceptionHandler handler = new GlobalExceptionHandler();

    @Test
    void handleUsernameAlreadyExists() {
        UsernameAlreadyExistsException ex = new UsernameAlreadyExistsException("Already exists");
        Map<String, Object> response = handler.handleUsernameExists(ex);

        assertEquals("USERNAME_ALREADY_EXISTS", response.get("error"));
        assertEquals("Username 'Already exists' already exists", response.get("message"));
    }

    @Test
    void handleInvalidCredentials() {
        InvalidCredentialsException ex = new InvalidCredentialsException();
        ResponseEntity<?> response = handler.handleInvalidCredentials(ex);

        assertEquals(HttpStatus.UNAUTHORIZED, response.getStatusCode());
        Map<String, Object> body = (Map<String, Object>) response.getBody();
        assertEquals("Invalid username or password", body.get("message"));
    }

    @Test
    void handleNotFound() {
        NoSuchElementException ex = new NoSuchElementException("Not found");
        ResponseEntity<?> response = handler.handleNotFound(ex);

        assertEquals(HttpStatus.NOT_FOUND, response.getStatusCode());
        Map<String, Object> body = (Map<String, Object>) response.getBody();
        assertEquals("Not found", body.get("message"));
    }

    @Test
    void handleAccessDenied() {
        AccessDeniedException ex = new AccessDeniedException("Forbidden");
        ResponseEntity<?> response = handler.handleAccessDenied(ex);

        assertEquals(HttpStatus.FORBIDDEN, response.getStatusCode());
        Map<String, Object> body = (Map<String, Object>) response.getBody();
        assertEquals("Forbidden", body.get("message"));
    }

    @Test
    void handleBadRequest() {
        IllegalArgumentException ex = new IllegalArgumentException("Bad");
        ResponseEntity<?> response = handler.handleBadRequest(ex);

        assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
    }

    @Test
    void handleConflict() {
        IllegalStateException ex = new IllegalStateException("Conflict");
        ResponseEntity<?> response = handler.handleIllegalState(ex);

        assertEquals(HttpStatus.CONFLICT, response.getStatusCode());
    }
}
