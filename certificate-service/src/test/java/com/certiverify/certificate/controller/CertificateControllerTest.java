package com.certiverify.certificate.controller;

import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.certiverify.certificate.dto.CertificateResponse;
import com.certiverify.certificate.service.CertificateService;
import java.time.LocalDateTime;
import org.junit.jupiter.api.Test;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.web.server.ResponseStatusException;

@WebMvcTest(CertificateController.class)
class CertificateControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private CertificateService certificateService;

    @Test
    void putUpdatesCertificateAndReturnsOk() throws Exception {
        when(certificateService.updateCertificate(
                eq(12L), org.mockito.ArgumentMatchers.any()))
                .thenReturn(new CertificateResponse(
                        12L,
                        22L,
                        33L,
                        "Updated course",
                        "CERT-existing",
                        "hash-existing",
                        "SIGN-existing",
                        "QR-existing",
                        LocalDateTime.now()));

        mockMvc.perform(put("/certificates/12")
                .contentType("application/json")
                .content("""
                        {
                          "applicationId": 22,
                          "userId": 33,
                          "courseName": "Updated course"
                        }
                        """))
                .andExpect(status().isOk());
    }

    @Test
    void missingCertificateReturnsNotFound() throws Exception {
        when(certificateService.getCertificateById(99L))
                .thenThrow(new ResponseStatusException(
                        org.springframework.http.HttpStatus.NOT_FOUND,
                        "Certificate not found with ID: 99"));

        mockMvc.perform(get("/certificates/99"))
                .andExpect(status().isNotFound());
    }
}
