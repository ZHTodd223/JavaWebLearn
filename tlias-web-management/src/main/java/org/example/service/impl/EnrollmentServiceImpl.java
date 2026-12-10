package org.example.service.impl;

import lombok.extern.slf4j.Slf4j;
import org.example.exception.EnrollmentException;
import org.example.mapper.CourseMapper;
import org.example.mapper.EnrollmentMapper;
import org.example.mapper.StudentMapper;
import org.example.pojo.Course;
import org.example.pojo.Enrollment;
import org.example.pojo.EnrollmentCreateDTO;
import org.example.service.EnrollmentService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;


@Slf4j
@Service
public class EnrollmentServiceImpl implements EnrollmentService {

    @Autowired
    private EnrollmentMapper enrollmentMapper;
    @Autowired
    private CourseMapper courseMapper;
    @Autowired
    private StudentMapper studentMapper;

    @Transactional(rollbackFor = Exception.class)
    @Override
    public Long createEnrollment(EnrollmentCreateDTO enrollmentCreateDTO) throws EnrollmentException {
        //0.参数校验：两个 ID 都是必填。
        //   studentId 下面要用 Math.toIntExact 转成 Integer 查学员，所以先挡住空值和超出 int 范围的取值，
        //   否则会抛空指针/算术异常，落到兜底处理器变成"程序出错啦~"
        Long courseId = enrollmentCreateDTO.getCourseId();
        Long studentId = enrollmentCreateDTO.getStudentId();
        if (courseId == null || studentId == null) {
            throw new EnrollmentException("课程ID和学员ID不能为空");
        }
        if (studentId < 1 || studentId > Integer.MAX_VALUE) {
            throw new EnrollmentException("学员ID不合法");
        }

        //业务判断
        //1,判断课程是否存在
        Course course = courseMapper.getById(courseId);

        if (course == null) {
            throw new EnrollmentException("报名课程不存在");
        }
        //2.判断学员是否存在
        if (studentMapper.getInfoById(Math.toIntExact(studentId))==null){
            throw  new EnrollmentException("学生不存在");
        }
        //3.判断课程是否开放报名
        if (course.getStatus()!=1){
            throw  new EnrollmentException("课程未开放");
        }
        //4.判断学员是否重复报名
        if (enrollmentMapper.doesStudentCourseEnrollmentExist(courseId, studentId)) {
            throw  new EnrollmentException("重复报名");
        }
        //5.判断课程是否还有名额（比较已经报名人数和容量）
        if (course.getEnrolledCount() >= course.getCapacity()) {
            throw new EnrollmentException("课程容量已满");
        }


        //强转为Enrollment
        Enrollment enrollment = new Enrollment();
        enrollment.setCourseId(courseId);
        enrollment.setStudentId(studentId);


        //课程报名容量新加1
        if (courseMapper.increaseEnrolledCount(course.getId()) != 1) {
            throw new EnrollmentException("课程已满或未开放报名");
        }
        //插入报名表
        if (enrollmentMapper.createEnrollment(enrollment) != 1
                || enrollment.getId() == null) {
            throw new EnrollmentException("报名失败");
        }



        return enrollment.getId();
    }

    @Transactional(rollbackFor = Exception.class)
    @Override
    public void deleteEnrollment(Long id) throws EnrollmentException {

        // 1. 查询报名记录
        Enrollment enrollment = enrollmentMapper.getEnrollmentById(id);

        if (enrollment == null) {
            throw new EnrollmentException("报名记录不存在");
        }

        // 2. 获取课程ID
        Long courseId = enrollment.getCourseId();

        // 3. 减少课程已报名人数
        if (courseMapper.decreaseEnrolledCount(courseId) != 1) {
            throw new EnrollmentException("退课失败");
        }

        // 4. 删除报名记录
        if (enrollmentMapper.deleteEnrollmentById(id) != 1) {
            throw new EnrollmentException("退课失败");
        }
    }
}
