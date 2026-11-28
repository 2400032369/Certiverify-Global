package com.certiverify.certificate.controller;

import com.certiverify.certificate.dto.CertificateRequest;
import com.certiverify.certificate.dto.CertificateResponse;
import com.certiverify.certificate.service.CertificateService;

import jakarta.validation.Valid;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import org.springframework.web.bind.annotation.*;

import java.util.List;
import io.swagger.v3.oas.annotations.tags.Tag;

@RestController
@RequestMapping("/certificates")
@Tag(name = "Certificates", description = "Digital certificate issuance and lifecycle")
public class CertificateController {

    private final CertificateService certificateService;

    public CertificateController(
            CertificateService certificateService) {

        this.certificateService = certificateService;
    }

    // CREATE CERTIFICATE
    @PostMapping
    public ResponseEntity<CertificateResponse> createCertificate(
            @Valid @RequestBody CertificateRequest request) {

        CertificateResponse response =
                certificateService.createCertificate(request);

        return new ResponseEntity<>(
                response,
                HttpStatus.CREATED
        );
    }

    // GET ALL CERTIFICATES
    @GetMapping
    public ResponseEntity<List<CertificateResponse>>
    getAllCertificates() {

        List<CertificateResponse> certificates =
                certificateService.getAllCertificates();

        return new ResponseEntity<>(
                certificates,
                HttpStatus.OK
        );
    }

    // GET CERTIFICATE BY ID
    @GetMapping("/{id}")
    public ResponseEntity<CertificateResponse>
    getCertificateById(
            @PathVariable Long id) {

        CertificateResponse certificate =
                certificateService.getCertificateById(id);

        return new ResponseEntity<>(
                certificate,
                HttpStatus.OK
        );
    }

    // UPDATE CERTIFICATE METADATA
    @PutMapping("/{id}")
    public ResponseEntity<CertificateResponse> updateCertificate(
            @PathVariable Long id,
            @Valid @RequestBody CertificateRequest request) {

        return ResponseEntity.ok(
                certificateService.updateCertificate(id, request));
    }

    // DELETE CERTIFICATE
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteCertificate(
            @PathVariable Long id) {

        certificateService.deleteCertificate(id);

        return new ResponseEntity<>(
                HttpStatus.NO_CONTENT
        );
    }
}