package org.example.mapper;


import org.apache.ibatis.annotations.*;
import org.example.pojo.CourseStudentVO;
import org.example.pojo.Enrollment;
import org.example.pojo.EnrollmentCreateDTO;
import org.example.pojo.Result;
import org.example.pojo.StudentCourseVO;
import org.springframework.stereotype.Service;
import org.springframework.web.bind.annotation.DeleteMapping;

import java.util.List;

@Mapper
public interface EnrollmentMapper {
    /**
     *新增报名表
     * @return
     */
    @Options(useGeneratedKeys = true, keyProperty = "id")
    @Insert("insert into course_enrollment(course_id, student_id) VALUES (#{courseId},#{studentId})")
    int craetEnrollment(Enrollment enrollment);

    /**
     * 查询是否存在重复报名表
     * @return
     */
    @Select("select count(1) > 0 from course_enrollment where course_id=#{courseId} and student_id=#{studentId}")
    boolean doesStudentCourseEnrollmentExist(@Param("courseId") Long courseId, @Param("studentId") Long studentId);

    /**
     * 根据id查询报名记录
     */
    @Select("SELECT * FROM course_enrollment WHERE id = #{id}")
    Enrollment getEnrollmentById(@Param("id") Long id);

    /**
     * 删除报名记录。
     */
    @Delete("DELETE FROM course_enrollment WHERE id = #{id}")
    int deleteEnrollmentById(@Param("id") Long id);

    /**
     * 查询指定课程的报名学员，一条 JOIN 语句完成，避免逐条查询学员信息
     * @param courseId 课程ID
     * @return 报名学员列表，没有报名记录时返回空列表
     */
    @Select("SELECT e.id AS enrollment_id, e.student_id, s.name AS student_name, s.no AS student_no, e.create_time " +
            "FROM course_enrollment e JOIN student s ON s.id = e.student_id " +
            "WHERE e.course_id = #{courseId} ORDER BY e.id ASC")
    List<CourseStudentVO> listStudentsByCourseId(@Param("courseId") Long courseId);

    /**
     * 查询指定学员已报名的课程，已停止报名的课程同样返回
     * @param studentId 学员ID
     * @return 已报名课程列表，没有报名记录时返回空列表
     */
    @Select("SELECT e.id AS enrollment_id, e.course_id, c.name AS course_name, c.teacher_id, " +
            "c.capacity, c.enrolled_count, c.status, e.create_time " +
            "FROM course_enrollment e JOIN course c ON c.id = e.course_id " +
            "WHERE e.student_id = #{studentId} ORDER BY e.id ASC")
    List<StudentCourseVO> listCoursesByStudentId(@Param("studentId") Integer studentId);

}
