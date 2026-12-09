package org.example.service;

import org.example.pojo.CourseStudentVO;
import org.example.pojo.StudentCourseVO;

import java.util.List;

/**
 * 报名关联查询服务，与报名/退课的写操作分开，避免改动原有事务逻辑
 */
public interface EnrollmentQueryService {
    /**
     * 查询指定课程的报名学员
     */
    List<CourseStudentVO> listStudentsByCourse(Long courseId);

    /**
     * 查询指定学员已报名的课程
     */
    List<StudentCourseVO> listCoursesByStudent(Integer studentId);
}
