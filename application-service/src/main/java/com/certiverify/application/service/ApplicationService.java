
package com.certiverify.application.service;

import com.certiverify.application.dto.ApplicationResponse;
import com.certiverify.application.entity.Application;
import com.certiverify.application.entity.ApplicationStatus;
import com.certiverify.application.repository.ApplicationRepository;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class ApplicationService {

    private final ApplicationRepository applicationRepository;

    public ApplicationService(ApplicationRepository applicationRepository) {
        this.applicationRepository = applicationRepository;
    }

    // CREATE APPLICATION
    public ApplicationResponse createApplication(
            Long userId,
            String courseName) {

        Application application = new Application();

        application.setUserId(userId);
        application.setCourseName(courseName);
        application.setStatus(ApplicationStatus.PENDING);

        LocalDateTime now = LocalDateTime.now();

        application.setApplicationDate(now);
        application.setUpdatedAt(now);

        Application savedApplication =
                applicationRepository.save(application);

        return convertToResponse(savedApplication);
    }

    // GET ALL APPLICATIONS
    public List<ApplicationResponse> getAllApplications() {

        return applicationRepository.findAll()
                .stream()
                .map(this::convertToResponse)
                .toList();
    }

    // GET APPLICATION BY ID
    public ApplicationResponse getApplicationById(Long id) {

        Application application = findApplicationById(id);

        return convertToResponse(application);
    }

    // UPDATE APPLICATION
    @Transactional
    public ApplicationResponse updateApplication(
            Long id,
            Long userId,
            String courseName,
            ApplicationStatus status) {

        Application application = findApplicationById(id);

        application.setUserId(userId);
        application.setCourseName(courseName);

        if (status != null) {
            application.setStatus(status);
        }

        application.setUpdatedAt(LocalDateTime.now());

        Application updatedApplication =
                applicationRepository.save(application);

        return convertToResponse(updatedApplication);
    }

    // DELETE APPLICATION
    public void deleteApplication(Long id) {

        Application application = findApplicationById(id);

        applicationRepository.delete(application);
    }

    // FIND APPLICATION OR RETURN 404
    private Application findApplicationById(Long id) {

        return applicationRepository.findById(id)
                .orElseThrow(() ->
                        new ResponseStatusException(
                                HttpStatus.NOT_FOUND,
                                "Application not found with ID: " + id
                        )
                );
    }

    // ENTITY TO DTO
    private ApplicationResponse convertToResponse(
            Application application) {

        return new ApplicationResponse(
                application.getApplicationId(),
                application.getUserId(),
                application.getCourseName(),
                application.getStatus(),
                application.getApplicationDate(),
                application.getUpdatedAt()
        );
    }
}
