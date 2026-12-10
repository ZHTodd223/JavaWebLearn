package org.example.service;


import org.example.exception.EnrollmentException;
import org.example.pojo.EnrollmentCreateDTO;

public interface EnrollmentService {
    Long createEnrollment(EnrollmentCreateDTO enrollmentCreateDTO) throws EnrollmentException;

    void deleteEnrollment(Long id) throws EnrollmentException;
}
