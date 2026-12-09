package org.example.service.iml;

import lombok.extern.slf4j.Slf4j;
import org.example.exception.CourseException;
import org.example.exception.EnrollmentException;
import org.example.mapper.CourseMapper;
import org.example.mapper.EnrollmentMapper;
import org.example.mapper.StudentMapper;
import org.example.pojo.Course;
import org.example.pojo.Enrollment;
import org.example.pojo.EnrollmentCreateDTO;
import org.example.pojo.Result;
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
    public Long creatEnrollment(EnrollmentCreateDTO enrollmentCreateDTO) throws EnrollmentException {
        //业务判断
        //1,判断课程是否存在
        Course course = courseMapper.getById(
                enrollmentCreateDTO.getCourseId());

        if (course == null) {
            throw new EnrollmentException("报名课程不存在");
        }
        //2.判断学学员是否存在
        if (studentMapper.getInfoByid(Math.toIntExact(enrollmentCreateDTO.getStudentId()))==null){
            throw  new EnrollmentException("学生不存在");
        }
        //3.判断课程是否开放报名
        if (course.getStatus()!=1){
            throw  new EnrollmentException("课程未开放");
        }
        //4.判断学员是否重复报名
        if (enrollmentMapper.doesStudentCourseEnrollmentExist(enrollmentCreateDTO.getCourseId(), enrollmentCreateDTO.getStudentId())) {
            throw  new EnrollmentException("重复报名");
        }
        //5.判断课程是否还有名额（比较已经报名人数和容量）
        if (course.getEnrolledCount() >= course.getCapacity()) {
            throw new EnrollmentException("课程容量已满");
        }


        //强转为Enrollment
        Enrollment enrollment = new Enrollment();
        enrollment.setCourseId(enrollmentCreateDTO.getCourseId());
        enrollment.setStudentId(enrollmentCreateDTO.getStudentId());


        //课程报名容量新加1
        if (courseMapper.increaseEnrolledCount(course.getId()) != 1) {
            throw new EnrollmentException("课程已满或未开放报名");
        }
        //插入报名表
        if (enrollmentMapper.craetEnrollment(enrollment) != 1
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
