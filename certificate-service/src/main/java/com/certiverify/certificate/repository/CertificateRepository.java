
package com.certiverify.certificate.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import com.certiverify.certificate.entity.Certificate;

import java.util.Optional;
import java.util.List;

public interface CertificateRepository
        extends JpaRepository<Certificate, Long> {

    // Find certificate using certificate number
    Optional<Certificate> findByCertificateNumber(
            String certificateNumber);

    // Find all certificates issued to a user
    List<Certificate> findByUserId(Long userId);

    // Find certificate associated with an application
    Optional<Certificate> findByApplicationId(Long applicationId);

    // Check if certificate number already exists
    boolean existsByCertificateNumber(String certificateNumber);
}