package com.certiverify.certificate.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.when;
import static org.mockito.Mockito.verify;

import java.util.Optional;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.web.server.ResponseStatusException;

import com.certiverify.certificate.entity.Certificate;
import com.certiverify.certificate.dto.CertificateRequest;
import com.certiverify.certificate.dto.CertificateResponse;
import com.certiverify.certificate.repository.CertificateRepository;

@ExtendWith(MockitoExtension.class)
class CertificateServiceTest {

    @Mock
    private CertificateRepository certificateRepository;

    @Test
    void missingCertificateIsNotFound() {
        CertificateService service = new CertificateService(
                certificateRepository);
        when(certificateRepository.findById(99L))
                .thenReturn(Optional.empty());

        ResponseStatusException exception = assertThrows(
                ResponseStatusException.class,
                () -> service.getCertificateById(99L));

        assertEquals(404, exception.getStatusCode().value());
    }

    @Test
    void updatePreservesGeneratedFieldsAndId() {
        Certificate existing = new Certificate();
        existing.setCertificateId(12L);
        existing.setCertificateNumber("CERT-existing");
        existing.setCertificateHash("hash-existing");
        existing.setDigitalSignature("SIGN-existing");
        existing.setQrCode("QR-existing");

        CertificateRequest request = new CertificateRequest();
        request.setApplicationId(22L);
        request.setUserId(33L);
        request.setCourseName("Updated course");

        when(certificateRepository.findById(12L))
                .thenReturn(Optional.of(existing));
        when(certificateRepository.save(existing)).thenReturn(existing);

        CertificateResponse response = new CertificateService(
                certificateRepository).updateCertificate(12L, request);

        assertEquals(12L, response.getCertificateId());
        assertEquals(22L, response.getApplicationId());
        assertEquals(33L, response.getUserId());
        assertEquals("Updated course", response.getCourseName());
        assertEquals("CERT-existing", response.getCertificateNumber());
        assertEquals("hash-existing", response.getCertificateHash());
        assertEquals("SIGN-existing", response.getDigitalSignature());
        assertEquals("QR-existing", response.getQrCode());
        verify(certificateRepository).save(existing);
    }

    @Test
    void updateMissingCertificateIsNotFound() {
        CertificateRequest request = new CertificateRequest();
        request.setApplicationId(22L);
        request.setUserId(33L);
        request.setCourseName("Updated course");
        when(certificateRepository.findById(99L))
                .thenReturn(Optional.empty());

        ResponseStatusException exception = assertThrows(
                ResponseStatusException.class,
                () -> new CertificateService(certificateRepository)
                        .updateCertificate(99L, request));

        assertEquals(404, exception.getStatusCode().value());
    }
}
