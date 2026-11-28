package com.certiverify.certificate.service;

import com.certiverify.certificate.dto.CertificateRequest;
import com.certiverify.certificate.dto.CertificateResponse;
import com.certiverify.certificate.entity.Certificate;
import com.certiverify.certificate.repository.CertificateRepository;

import org.springframework.stereotype.Service;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

@Service
public class CertificateService {

    private final CertificateRepository certificateRepository;

    public CertificateService(
            CertificateRepository certificateRepository) {

        this.certificateRepository = certificateRepository;
    }

    // CREATE CERTIFICATE
    public CertificateResponse createCertificate(
            CertificateRequest request) {

        Certificate certificate = new Certificate();

        certificate.setApplicationId(
                request.getApplicationId()
        );

        certificate.setUserId(
                request.getUserId()
        );

        certificate.setCourseName(
                request.getCourseName()
        );

        certificate.setCertificateNumber(
                "CERT-" + UUID.randomUUID()
        );

        certificate.setCertificateHash(
                UUID.randomUUID().toString()
        );

        certificate.setDigitalSignature(
                "SIGN-" + UUID.randomUUID()
        );

        certificate.setQrCode(
                "QR-" + UUID.randomUUID()
        );

        certificate.setIssuedAt(
                LocalDateTime.now()
        );

        Certificate savedCertificate =
                certificateRepository.save(certificate);

        return convertToResponse(savedCertificate);
    }

    // GET ALL CERTIFICATES
    public List<CertificateResponse> getAllCertificates() {

        return certificateRepository.findAll()
                .stream()
                .map(this::convertToResponse)
                .toList();
    }

    // GET CERTIFICATE BY ID
    public CertificateResponse getCertificateById(Long id) {

        Certificate certificate =
                certificateRepository.findById(id)
                        .orElseThrow(() ->
                                new ResponseStatusException(
                                        HttpStatus.NOT_FOUND,
                                        "Certificate not found with ID: "
                                                + id
                                )
                        );

        return convertToResponse(certificate);
    }

    // DELETE CERTIFICATE
    public void deleteCertificate(Long id) {

        Certificate certificate = certificateRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Certificate not found with ID: " + id));

        certificateRepository.delete(certificate);
    }

    // UPDATE CERTIFICATE METADATA
    public CertificateResponse updateCertificate(
            Long id, CertificateRequest request) {

        Certificate certificate = certificateRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Certificate not found with ID: " + id));

        certificate.setApplicationId(request.getApplicationId());
        certificate.setUserId(request.getUserId());
        certificate.setCourseName(request.getCourseName());

        return convertToResponse(certificateRepository.save(certificate));
    }

    // ENTITY → DTO
    private CertificateResponse convertToResponse(
            Certificate certificate) {

        return new CertificateResponse(
                certificate.getCertificateId(),
                certificate.getApplicationId(),
                certificate.getUserId(),
                certificate.getCourseName(),
                certificate.getCertificateNumber(),
                certificate.getCertificateHash(),
                certificate.getDigitalSignature(),
                certificate.getQrCode(),
                certificate.getIssuedAt()
        );
    }
}