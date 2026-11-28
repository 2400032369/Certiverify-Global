
package com.certiverify.verification.controller;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.certiverify.verification.entity.Verification;
import com.certiverify.verification.service.VerificationService;
import jakarta.validation.Valid;
import io.swagger.v3.oas.annotations.tags.Tag;

@RestController
@RequestMapping("/verifications")
@Tag(name = "Verifications", description = "Certificate verification and integrity checks")
public class VerificationController {

    private final VerificationService verificationService;

    public VerificationController(VerificationService verificationService) {
        this.verificationService = verificationService;
    }

    // Create a verification record
    @PostMapping
    public ResponseEntity<Verification> createVerification(
            @Valid @RequestBody Verification verification) {

        Verification created =
                verificationService.createVerification(verification);

        return new ResponseEntity<>(created, HttpStatus.CREATED);
    }

    // Get all verification records
    @GetMapping
    public ResponseEntity<List<Verification>> getAllVerifications() {
        return ResponseEntity.ok(
                verificationService.getAllVerifications());
    }

    // Get verification by ID
    @GetMapping("/{id}")
    public ResponseEntity<Verification> getVerificationById(
            @PathVariable("id") Long id) {

        return ResponseEntity.ok(
                verificationService.getVerificationById(id));
    }

    // Update an existing verification record
    @PutMapping("/{id}")
    public ResponseEntity<Verification> updateVerification(
            @PathVariable("id") Long id,
            @Valid @RequestBody Verification verification) {

        Verification updated =
                verificationService.updateVerification(id, verification);

        return ResponseEntity.ok(updated);
    }

    // Delete a verification record
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteVerification(
            @PathVariable("id") Long id) {

        verificationService.deleteVerification(id);

        return ResponseEntity.noContent().build();
    }
}
