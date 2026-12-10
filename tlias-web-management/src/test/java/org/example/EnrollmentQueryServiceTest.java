package org.example;

import org.example.exception.CourseException;
import org.example.exception.StudentException;
import org.example.mapper.CourseMapper;
import org.example.mapper.EnrollmentMapper;
import org.example.mapper.StudentMapper;
import org.example.pojo.Course;
import org.example.pojo.CourseStudentVO;
import org.example.pojo.Student;
import org.example.pojo.StudentCourseVO;
import org.example.service.impl.EnrollmentQueryServiceImpl;
import org.junit.jupiter.api.Test;
import org.springframework.test.util.ReflectionTestUtils;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

class EnrollmentQueryServiceTest {

    private EnrollmentQueryServiceImpl service(EnrollmentMapper enrollmentMapper,
                                               CourseMapper courseMapper,
                                               StudentMapper studentMapper) {
        EnrollmentQueryServiceImpl service = new EnrollmentQueryServiceImpl();
        ReflectionTestUtils.setField(service, "enrollmentMapper", enrollmentMapper);
        ReflectionTestUtils.setField(service, "courseMapper", courseMapper);
        ReflectionTestUtils.setField(service, "studentMapper", studentMapper);
        return service;
    }

    @Test
    void checksExistenceBeforeJoinQueries() {
        EnrollmentMapper enrollmentMapper = mock(EnrollmentMapper.class);
        CourseMapper courseMapper = mock(CourseMapper.class);
        StudentMapper studentMapper = mock(StudentMapper.class);
        EnrollmentQueryServiceImpl service = service(enrollmentMapper, courseMapper, studentMapper);

        // 课程不存在时抛业务异常，且不执行关联查询
        assertThrows(CourseException.class, () -> service.listStudentsByCourse(999L));
        verify(enrollmentMapper, never()).listStudentsByCourseId(anyLong());

        when(courseMapper.getById(101L)).thenReturn(new Course());
        CourseStudentVO vo = new CourseStudentVO();
        vo.setStudentName("张三");
        when(enrollmentMapper.listStudentsByCourseId(101L)).thenReturn(List.of(vo));
        assertEquals("张三", service.listStudentsByCourse(101L).get(0).getStudentName());

        // 学员不存在时抛业务异常，且不执行关联查询
        assertThrows(StudentException.class, () -> service.listCoursesByStudent(999));
        verify(enrollmentMapper, never()).listCoursesByStudentId(anyInt());

        when(studentMapper.getInfoById(7)).thenReturn(new Student());
        StudentCourseVO courseVO = new StudentCourseVO();
        courseVO.setCourseId(101L);
        when(enrollmentMapper.listCoursesByStudentId(7)).thenReturn(List.of(courseVO));
        assertEquals(101L, service.listCoursesByStudent(7).get(0).getCourseId());
    }
}
