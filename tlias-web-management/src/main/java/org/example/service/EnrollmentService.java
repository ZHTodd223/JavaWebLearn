package org.example.service;


import org.example.exception.EnrollmentException;
import org.example.pojo.EnrollmentCreateDTO;
import org.example.pojo.Result;

public interface EnrollmentService {
    Long creatEnrollment(EnrollmentCreateDTO enrollmentCreateDTO) throws EnrollmentException;

    void deleteEnrollment(Long id) throws EnrollmentException;
}
