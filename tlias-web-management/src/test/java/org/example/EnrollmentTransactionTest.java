package org.example;

import org.example.exception.EnrollmentException;
import org.example.mapper.CourseMapper;
import org.example.mapper.EnrollmentMapper;
import org.example.pojo.EnrollmentCreateDTO;
import org.example.service.EnrollmentService;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.condition.EnabledIfEnvironmentVariable;
import org.springframework.aop.support.AopUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.mock.mockito.SpyBean;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;

import java.util.Map;
import java.util.UUID;
import java.util.concurrent.atomic.AtomicInteger;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@SpringBootTest
@EnabledIfEnvironmentVariable(named = "ENROLLMENT_TEST_DB_URL", matches = ".+")
class EnrollmentTransactionTest {
    @DynamicPropertySource
    static void database(DynamicPropertyRegistry registry) {
        String url = System.getenv("ENROLLMENT_TEST_DB_URL");
        // Only allow an explicitly named, disposable test schema; never use application.yml's business URL.
        if (url == null || !url.matches("jdbc:mysql://[^/?#]+/tlias_tx_test_[a-zA-Z0-9_]+(\\?.*)?")) {
            throw new IllegalArgumentException("ENROLLMENT_TEST_DB_URL must point to a dedicated tlias_tx_test_* schema");
        }
        registry.add("spring.datasource.url", () -> url);
        registry.add("spring.datasource.username", () -> System.getenv().getOrDefault("ENROLLMENT_TEST_DB_USERNAME", "root"));
        registry.add("spring.datasource.password", () -> System.getenv().getOrDefault("ENROLLMENT_TEST_DB_PASSWORD", ""));
    }

    @Autowired EnrollmentService service;
    @Autowired JdbcTemplate jdbc;
    @SpyBean EnrollmentMapper enrollmentMapper;
    @SpyBean CourseMapper courseMapper;
    private long courseId;
    private long studentId;

    @BeforeEach
    void prepare() {
        assertTrue(AopUtils.isAopProxy(service), "Service must be called through Spring's transaction proxy");
        String marker = UUID.randomUUID().toString();
        jdbc.update("insert into student(name, no) values (?, ?)", "transaction test", marker);
        studentId = jdbc.queryForObject("select id from student where no = ?", Long.class, marker);
        jdbc.update("insert into course(name, capacity, enrolled_count, status) values (?, 30, 0, 1)", marker);
        courseId = jdbc.queryForObject("select id from course where name = ?", Long.class, marker);
    }

    @AfterEach
    void cleanup() {
        reset(enrollmentMapper, courseMapper);
        if (courseId != 0) {
            jdbc.update("delete from course_enrollment where course_id = ?", courseId);
            jdbc.update("delete from course where id = ?", courseId);
        }
        if (studentId != 0) jdbc.update("delete from student where id = ?", studentId);
    }

    @Test
    void enrollmentInsertFailureRollsBackCount() {
        assertState(0, 0);
        AtomicInteger updated = new AtomicInteger(-1);
        doAnswer(invocation -> { updated.set(jdbc.queryForObject("select enrolled_count from course where id = ?", Integer.class, courseId)); return 0; })
                .when(enrollmentMapper).createEnrollment(any());
        EnrollmentCreateDTO dto = new EnrollmentCreateDTO();
        dto.setCourseId(courseId);
        dto.setStudentId(studentId);

        EnrollmentException exception = assertThrows(EnrollmentException.class, () -> service.createEnrollment(dto));
        assertEquals("报名失败", exception.getMessage());
        assertEquals(1, updated.get());
        verify(courseMapper).increaseEnrolledCount(courseId);
        verify(enrollmentMapper).createEnrollment(any());
        assertState(0, 0);
        System.out.println("报名: EnrollmentException; createEnrollment returned 0; count 0 -> 0, records 0 -> 0, capacity 30 -> 30, status 1 -> 1");
    }

    @Test
    void enrollmentDeleteFailureRollsBackCount() {
        jdbc.update("update course set enrolled_count = 1 where id = ?", courseId);
        jdbc.update("insert into course_enrollment(course_id, student_id) values (?, ?)", courseId, studentId);
        Long enrollmentId = jdbc.queryForObject("select id from course_enrollment where course_id = ? and student_id = ?", Long.class, courseId, studentId);
        assertState(1, 1);
        AtomicInteger updated = new AtomicInteger(-1);
        doAnswer(invocation -> { updated.set(jdbc.queryForObject("select enrolled_count from course where id = ?", Integer.class, courseId)); return 0; })
                .when(enrollmentMapper).deleteEnrollmentById(enrollmentId);

        EnrollmentException exception = assertThrows(EnrollmentException.class, () -> service.deleteEnrollment(enrollmentId));
        assertEquals("退课失败", exception.getMessage());
        assertEquals(0, updated.get());
        verify(courseMapper).decreaseEnrolledCount(courseId);
        verify(enrollmentMapper).deleteEnrollmentById(enrollmentId);
        assertState(1, 1);
        assertEquals(1, jdbc.queryForObject("select count(*) from course_enrollment where id = ? and course_id = ? and student_id = ?", Integer.class, enrollmentId, courseId, studentId));
        System.out.println("退课: EnrollmentException; deleteEnrollmentById returned 0; count 1 -> 1, records 1 -> 1, capacity 30 -> 30, status 1 -> 1");
    }

    private void assertState(int count, int records) {
        Map<String, Object> course = jdbc.queryForMap("select enrolled_count, capacity, status from course where id = ?", courseId);
        assertEquals(count, ((Number) course.get("enrolled_count")).intValue());
        assertEquals(30, ((Number) course.get("capacity")).intValue());
        assertEquals(1, ((Number) course.get("status")).intValue());
        assertEquals(records, jdbc.queryForObject("select count(*) from course_enrollment where course_id = ?", Integer.class, courseId));
    }
}

