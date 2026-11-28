package com.certiverify.application.controller;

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

import com.certiverify.application.dto.ApplicationRequest;
import com.certiverify.application.dto.ApplicationResponse;
import com.certiverify.application.entity.ApplicationStatus;
import com.certiverify.application.service.ApplicationService;

import jakarta.validation.Valid;
import io.swagger.v3.oas.annotations.tags.Tag;

@RestController
@RequestMapping("/applications")
@Tag(name = "Applications", description = "Certificate application lifecycle")
public class ApplicationController {

    private final ApplicationService applicationService;

    public ApplicationController(ApplicationService applicationService) {
        this.applicationService = applicationService;
    }

    // CREATE APPLICATION
    @PostMapping
    public ResponseEntity<ApplicationResponse> createApplication(
            @Valid @RequestBody ApplicationRequest request) {

        ApplicationResponse response =
                applicationService.createApplication(
                        request.getUserId(),
                        request.getCourseName());

        return new ResponseEntity<>(response, HttpStatus.CREATED);
    }

    // GET ALL APPLICATIONS
    @GetMapping
    public ResponseEntity<List<ApplicationResponse>> getAllApplications() {

        List<ApplicationResponse> applications =
                applicationService.getAllApplications();

        return ResponseEntity.ok(applications);
    }

    // GET APPLICATION BY ID
    @GetMapping("/{id}")
    public ResponseEntity<ApplicationResponse> getApplicationById(
            @PathVariable Long id) {

        ApplicationResponse application =
                applicationService.getApplicationById(id);

        return ResponseEntity.ok(application);
    }

    // UPDATE APPLICATION
    @PutMapping("/{id}")
    public ResponseEntity<ApplicationResponse> updateApplication(
            @PathVariable Long id,
            @Valid @RequestBody ApplicationRequest request) {

        ApplicationStatus status = request.getStatus();

        ApplicationResponse updated =
                applicationService.updateApplication(
                        id,
                        request.getUserId(),
                        request.getCourseName(),
                        status);

        return ResponseEntity.ok(updated);
    }

    // DELETE APPLICATION
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteApplication(
            @PathVariable Long id) {

        applicationService.deleteApplication(id);

        return ResponseEntity.noContent().build();
    }
}
