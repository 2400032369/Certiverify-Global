
package com.certiverify.verification.service;

import java.time.LocalDateTime;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClientException;
import org.springframework.web.client.RestTemplate;
import org.springframework.web.server.ResponseStatusException;

import com.certiverify.verification.entity.Verification;
import com.certiverify.verification.repository.VerificationRepository;

@Service
public class VerificationService {

    private final VerificationRepository verificationRepository;
    private final RestTemplate restTemplate;
    private final String certificateServiceUrl;

    // Constructor used by Spring
    @Autowired
    public VerificationService(
            VerificationRepository verificationRepository,
            @Value("${certificate.service.url:http://localhost:8083/certificates/}")
            String certificateServiceUrl) {

        this(verificationRepository, certificateServiceUrl, new RestTemplate());
    }

    // Constructor used for testing
    public VerificationService(
            VerificationRepository verificationRepository,
            String certificateServiceUrl,
            RestTemplate restTemplate) {

        this.verificationRepository = verificationRepository;
        this.restTemplate = restTemplate;
        this.certificateServiceUrl = certificateServiceUrl;
    }

    // CREATE AND VALIDATE VERIFICATION
    public Verification createVerification(Verification verification) {

        verification.setVerifiedAt(LocalDateTime.now());
        verification.setStatus("INVALID");

        validateCertificate(verification);

        return verificationRepository.save(verification);
    }

    // UPDATE AND REVALIDATE AN EXISTING VERIFICATION
    public Verification updateVerification(
            Long id, Verification updatedVerification) {

        Verification existing = verificationRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Verification not found with ID: " + id));

        existing.setCertificateId(updatedVerification.getCertificateId());
        existing.setCertificateHash(updatedVerification.getCertificateHash());
        existing.setVerifiedBy(updatedVerification.getVerifiedBy());
        existing.setVerifiedAt(LocalDateTime.now());
        existing.setStatus("INVALID");

        validateCertificate(existing);

        return verificationRepository.save(existing);
    }

    // CHECK CERTIFICATE EXISTENCE AND HASH
    private void validateCertificate(Verification verification) {

        try {
            if (verification.getCertificateId() == null
                    || verification.getCertificateHash() == null
                    || verification.getCertificateHash().isBlank()) {

                verification.setStatus("INVALID");
                return;
            }

            Long certificateId = Long.parseLong(
                    verification.getCertificateId());

            CertificateResponse certificate = restTemplate.getForObject(
                    certificateServiceUrl + certificateId,
                    CertificateResponse.class);

            if (certificate != null
                    && certificate.getCertificateHash() != null
                    && certificate.getCertificateHash().equals(
                            verification.getCertificateHash())) {

                verification.setStatus("VALID");
            }

        } catch (NumberFormatException | RestClientException e) {
            verification.setStatus("INVALID");
        }
    }

    // GET ALL VERIFICATIONS
    public List<Verification> getAllVerifications() {
        return verificationRepository.findAll();
    }

    // GET VERIFICATION BY ID
    public Verification getVerificationById(Long id) {

        return verificationRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Verification not found with ID: " + id));
    }

    // DELETE VERIFICATION
    public void deleteVerification(Long id) {

        if (!verificationRepository.existsById(id)) {
            throw new ResponseStatusException(
                    HttpStatus.NOT_FOUND,
                    "Verification not found with ID: " + id);
        }

        verificationRepository.deleteById(id);
    }

    // DTO FOR CERTIFICATE SERVICE RESPONSE
    public static class CertificateResponse {

        private Long certificateId;
        private String certificateHash;

        public CertificateResponse() {
        }

        public Long getCertificateId() {
            return certificateId;
        }

        public void setCertificateId(Long certificateId) {
            this.certificateId = certificateId;
        }

        public String getCertificateHash() {
            return certificateHash;
        }

        public void setCertificateHash(String certificateHash) {
            this.certificateHash = certificateHash;
        }
    }
}
