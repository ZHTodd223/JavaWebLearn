package org.example.service.impl;

import org.example.exception.CourseException;
import org.example.exception.StudentException;
import org.example.mapper.CourseMapper;
import org.example.mapper.EnrollmentMapper;
import org.example.mapper.StudentMapper;
import org.example.pojo.CourseStudentVO;
import org.example.pojo.StudentCourseVO;
import org.example.service.EnrollmentQueryService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class EnrollmentQueryServiceImpl implements EnrollmentQueryService {

    @Autowired
    private EnrollmentMapper enrollmentMapper;
    @Autowired
    private CourseMapper courseMapper;
    @Autowired
    private StudentMapper studentMapper;

    @Override
    public List<CourseStudentVO> listStudentsByCourse(Long courseId) {
        // 1. 校验课程是否存在，不存在时报明确的业务异常
        if (courseMapper.getById(courseId) == null) {
            throw new CourseException("课程不存在");
        }
        // 2. 一条 JOIN 语句取回报名记录和学员基本信息
        return enrollmentMapper.listStudentsByCourseId(courseId);
    }

    @Override
    public List<StudentCourseVO> listCoursesByStudent(Integer studentId) {
        // 1. 校验学员是否存在
        if (studentMapper.getInfoById(studentId) == null) {
            throw new StudentException("学员不存在");
        }
        // 2. 只做查询，不修改报名数据和课程数据；已停止报名的课程也会返回
        return enrollmentMapper.listCoursesByStudentId(studentId);
    }
}
