package com.certiverify.verification.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.when;

import java.util.Optional;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.web.client.RestTemplate;

import com.certiverify.verification.entity.Verification;
import com.certiverify.verification.repository.VerificationRepository;

@ExtendWith(MockitoExtension.class)
class VerificationServiceTest {

    @Mock
    private VerificationRepository verificationRepository;

    @Mock
    private RestTemplate restTemplate;

    @Test
    void matchingCertificateHashIsValid() {
        Verification input = new Verification(
                "12", "hash-12", "registrar", null, null);
        VerificationService.CertificateResponse certificate =
                new VerificationService.CertificateResponse();
        certificate.setCertificateId(12L);
        certificate.setCertificateHash("hash-12");

        when(restTemplate.getForObject(
                eq("http://certificate-service:8083/certificates/12"),
                eq(VerificationService.CertificateResponse.class)))
                .thenReturn(certificate);
        when(verificationRepository.save(input)).thenReturn(input);

        Verification result = new VerificationService(
                verificationRepository,
                "http://certificate-service:8083/certificates/",
                restTemplate).createVerification(input);

        assertEquals("VALID", result.getStatus());
    }

    @Test
    void missingCertificateIsRecordedAsInvalid() {
        Verification input = new Verification(
                "12", "hash-12", "registrar", null, null);
        when(restTemplate.getForObject(
                eq("http://certificate-service:8083/certificates/12"),
                eq(VerificationService.CertificateResponse.class)))
                .thenReturn(null);
        when(verificationRepository.save(input)).thenReturn(input);

        Verification result = new VerificationService(
                verificationRepository,
                "http://certificate-service:8083/certificates/",
                restTemplate).createVerification(input);

        assertEquals("INVALID", result.getStatus());
    }

    @Test
    void missingVerificationReturnsNotFound() {
        when(verificationRepository.findById(99L))
                .thenReturn(Optional.empty());

        VerificationService service = new VerificationService(
                verificationRepository,
                "http://certificate-service:8083/certificates/",
                restTemplate);

        org.springframework.web.server.ResponseStatusException exception =
                org.junit.jupiter.api.Assertions.assertThrows(
                        org.springframework.web.server.ResponseStatusException.class,
                        () -> service.getVerificationById(99L));

        assertEquals(404, exception.getStatusCode().value());
    }
}
