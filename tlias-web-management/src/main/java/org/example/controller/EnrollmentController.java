package org.example.controller;


import lombok.extern.slf4j.Slf4j;
import org.example.exception.EnrollmentException;
import org.example.pojo.Enrollment;
import org.example.pojo.EnrollmentCreateDTO;
import org.example.pojo.Result;
import org.example.service.EnrollmentService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

//报名表
@Slf4j
@RestController
@RequestMapping("/enrollments")
public class EnrollmentController {

    @Autowired
    EnrollmentService enrollmentService;

//    后台管理员为指定学员报名课程
    @PostMapping
    public Result createEnrollment(@RequestBody EnrollmentCreateDTO enrollmentCreateDTO) throws EnrollmentException {
            Long id = enrollmentService.creatEnrollment(enrollmentCreateDTO);

            return Result.success(Map.of(
                    "id", id,
                    "courseId", enrollmentCreateDTO.getCourseId(),
                    "studentId", enrollmentCreateDTO.getStudentId()
            ));

    }

    //学员退课
    @DeleteMapping("/{id}")
    public Result deleteEnrollment(@PathVariable Long id)
            throws EnrollmentException {
        enrollmentService.deleteEnrollment(id);
        return Result.success();
    }
}
