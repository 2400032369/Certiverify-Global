package com.certiverify.auth.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

class JwtServiceTest {

    private static final String TEST_SECRET =
            "MDEyMzQ1Njc4OWFiY2RlZjAxMjM0NTY3ODlhYmNkZWY=";

    @Test
    void generatesAndValidatesTokenWithClaims() {
        JwtService service = new JwtService(TEST_SECRET, 60_000);

        String token = service.generateToken("student@example.com", "STUDENT");

        assertTrue(service.isTokenValid(token));
        assertEquals("student@example.com", service.extractEmail(token));
        assertEquals("STUDENT", service.extractRole(token));
    }

    @Test
    void rejectsTamperedToken() {
        JwtService service = new JwtService(TEST_SECRET, 60_000);
        String token = service.generateToken("student@example.com", "STUDENT");

        assertFalse(service.isTokenValid(token + "tampered"));
    }

    @Test
    void rejectsExpiredToken() {
        JwtService service = new JwtService(TEST_SECRET, -1);

        assertFalse(service.isTokenValid(
                service.generateToken("student@example.com", "STUDENT")));
    }
}
