package com.certiverify.certificate.dto;

import java.time.LocalDateTime;

public class CertificateResponse {

    private Long certificateId;
    private Long applicationId;
    private Long userId;
    private String courseName;
    private String certificateNumber;
    private String certificateHash;
    private String digitalSignature;
    private String qrCode;
    private LocalDateTime issuedAt;

    public CertificateResponse(
            Long certificateId,
            Long applicationId,
            Long userId,
            String courseName,
            String certificateNumber,
            String certificateHash,
            String digitalSignature,
            String qrCode,
            LocalDateTime issuedAt) {

        this.certificateId = certificateId;
        this.applicationId = applicationId;
        this.userId = userId;
        this.courseName = courseName;
        this.certificateNumber = certificateNumber;
        this.certificateHash = certificateHash;
        this.digitalSignature = digitalSignature;
        this.qrCode = qrCode;
        this.issuedAt = issuedAt;
    }

    public Long getCertificateId() {
        return certificateId;
    }

    public Long getApplicationId() {
        return applicationId;
    }

    public Long getUserId() {
        return userId;
    }

    public String getCourseName() {
        return courseName;
    }

    public String getCertificateNumber() {
        return certificateNumber;
    }

    public String getCertificateHash() {
        return certificateHash;
    }

    public String getDigitalSignature() {
        return digitalSignature;
    }

    public String getQrCode() {
        return qrCode;
    }

    public LocalDateTime getIssuedAt() {
        return issuedAt;
    }
}