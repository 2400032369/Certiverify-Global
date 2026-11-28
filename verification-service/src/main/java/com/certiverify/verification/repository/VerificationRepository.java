
package com.certiverify.verification.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.certiverify.verification.entity.Verification;

@Repository
public interface VerificationRepository
        extends JpaRepository<Verification, Long> {
}