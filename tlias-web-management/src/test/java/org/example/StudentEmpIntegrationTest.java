package org.example;

import org.example.exception.StudentException;
import org.example.mapper.EmpExpMapper;
import org.example.pojo.Emp;
import org.example.pojo.EmpExpr;
import org.example.pojo.Student;
import org.example.service.EmpService;
import org.example.service.StudentService;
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

import java.util.List;
import java.util.UUID;
import java.util.concurrent.atomic.AtomicBoolean;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.anyList;
import static org.mockito.Mockito.*;

@SpringBootTest
@EnabledIfEnvironmentVariable(named = "ENROLLMENT_TEST_DB_URL", matches = ".+")
class StudentEmpIntegrationTest {
    @DynamicPropertySource
    static void database(DynamicPropertyRegistry registry) {
        String url = System.getenv("ENROLLMENT_TEST_DB_URL");
        if (url == null || !url.matches("jdbc:mysql://[^/?#]+/tlias_tx_test_[a-zA-Z0-9_]+(\\?.*)?")) {
            throw new IllegalArgumentException("Use a dedicated tlias_tx_test_* schema");
        }
        registry.add("spring.datasource.url", () -> url);
        registry.add("spring.datasource.username", () -> System.getenv().getOrDefault("ENROLLMENT_TEST_DB_USERNAME", "root"));
        registry.add("spring.datasource.password", () -> System.getenv().getOrDefault("ENROLLMENT_TEST_DB_PASSWORD", ""));
    }

    @Autowired JdbcTemplate jdbc;
    @Autowired StudentService studentService;
    @Autowired EmpService empService;
    @SpyBean EmpExpMapper expMapper;
    private String marker;
    private Integer studentId;
    private Integer courseId;
    private Integer empId;

    @BeforeEach
    void setup() {
        marker = UUID.randomUUID().toString();
        assertTrue(AopUtils.isAopProxy(empService));
    }

    @AfterEach
    void cleanup() {
        reset(expMapper);
        if (courseId != null) {
            jdbc.update("delete from course_enrollment where course_id = ?", courseId);
            jdbc.update("delete from course where id = ?", courseId);
        }
        if (studentId != null) jdbc.update("delete from student where id = ?", studentId);
        if (empId != null) {
            jdbc.update("delete from emp_expr where emp_id = ?", empId);
            jdbc.update("delete from emp where id = ?", empId);
        }
    }

    @Test
    void updateEnrolledStudentPreservesIdentityAndEnrollment() {
        jdbc.update("insert into student(name,no,phone,create_time,update_time,violation_count,violation_score) values ('before',?,'123','2020-01-02 03:04:05','2020-01-02 03:04:05',2,5)", marker);
        studentId = jdbc.queryForObject("select id from student where no=?", Integer.class, marker);
        jdbc.update("insert into course(name,capacity,enrolled_count,status) values (?,30,1,1)", marker);
        courseId = jdbc.queryForObject("select id from course where name=?", Integer.class, marker);
        jdbc.update("insert into course_enrollment(course_id,student_id) values (?,?)", courseId, studentId);
        Long enrollmentId = jdbc.queryForObject("select id from course_enrollment where course_id=?", Long.class, courseId);
        Student student = studentService.getInfoById(studentId);
        var created = student.getCreateTime();
        student.setName("after");
        student.setPhone(null);
        student.setCreateTime(null);
        studentService.update(student);
        Student actual = studentService.getInfoById(studentId);
        assertEquals(studentId, actual.getId());
        assertEquals(created, actual.getCreateTime());
        assertEquals("after", actual.getName());
        assertNull(actual.getPhone());
        assertEquals(2, actual.getViolationCount().intValue());
        assertEquals(5, actual.getViolationScore().intValue());
        assertEquals(1, jdbc.queryForObject("select enrolled_count from course where id=?", Integer.class, courseId).intValue());
        assertEquals(1, jdbc.queryForObject("select count(*) from course_enrollment where id=? and student_id=?", Integer.class, enrollmentId, studentId).intValue());
        studentService.update(actual); // A repeated identical update must succeed.
    }

    @Test
    void missingStudentFails() {
        Student student = new Student();
        student.setId(-1);
        student.setName("missing");
        assertThrows(StudentException.class, () -> studentService.update(student));
    }

    private Emp employee(String name, String company) {
        Emp emp = new Emp();
        emp.setUsername(marker);
        emp.setName(name);
        EmpExpr exp = new EmpExpr();
        exp.setCompany(company);
        emp.setExprList(List.of(exp));
        return emp;
    }

    @Test
    void employeeSaveUpdateAndDelete() {
        Emp emp = employee("before", "old");
        empService.save(emp);
        empId = emp.getId();
        assertNotNull(empId);
        assertEquals("old", jdbc.queryForObject("select company from emp_expr where emp_id=?", String.class, empId));
        emp.setName("after");
        emp.getExprList().get(0).setCompany("new");
        empService.update(emp);
        assertEquals("after", jdbc.queryForObject("select name from emp where id=?", String.class, empId));
        assertEquals("new", jdbc.queryForObject("select company from emp_expr where emp_id=?", String.class, empId));
        empService.delete(List.of(empId));
        assertEquals(0, count("select count(*) from emp where id=?", empId));
        assertEquals(0, count("select count(*) from emp_expr where emp_id=?", empId));
    }

    @Test
    void saveExperienceFailureRollsBackEmployee() {
        Emp emp = employee("save-failure", "new");
        AtomicBoolean reached = new AtomicBoolean();
        doAnswer(call -> {
            assertEquals(1, count("select count(*) from emp where username=?", marker));
            reached.set(true);
            throw new IllegalStateException("injected experience failure");
        }).when(expMapper).insertBatch(anyList());
        assertThrows(IllegalStateException.class, () -> empService.save(emp));
        assertTrue(reached.get());
        assertEquals(0, count("select count(*) from emp where username=?", marker));
    }

    @Test
    void updateExperienceFailureRollsBackBothTables() {
        Emp emp = employee("before", "old");
        empService.save(emp);
        empId = emp.getId();
        AtomicBoolean reached = new AtomicBoolean();
        doAnswer(call -> {
            assertEquals("after", jdbc.queryForObject("select name from emp where id=?", String.class, empId));
            assertEquals(0, count("select count(*) from emp_expr where emp_id=?", empId));
            reached.set(true);
            throw new IllegalStateException("injected experience failure");
        }).when(expMapper).insertBatch(anyList());
        emp.setName("after");
        emp.getExprList().get(0).setCompany("new");
        assertThrows(IllegalStateException.class, () -> empService.update(emp));
        assertTrue(reached.get());
        assertEquals("before", jdbc.queryForObject("select name from emp where id=?", String.class, empId));
        assertEquals("old", jdbc.queryForObject("select company from emp_expr where emp_id=?", String.class, empId));
    }

    @Test
    void courseForeignKeyPreventsPartialEmployeeDeletion() {
        Emp emp = employee("teacher", "old");
        empService.save(emp);
        empId = emp.getId();
        jdbc.update("insert into course(name,teacher_id,capacity,enrolled_count,status) values (?,?,30,0,1)", marker, empId);
        courseId = jdbc.queryForObject("select id from course where name=?", Integer.class, marker);
        assertThrows(org.springframework.dao.DataIntegrityViolationException.class, () -> empService.delete(List.of(empId)));
        assertEquals(1, count("select count(*) from emp where id=?", empId));
        assertEquals(1, count("select count(*) from emp_expr where emp_id=?", empId));
        assertEquals(1, count("select count(*) from course where id=? and teacher_id=" + empId, courseId));
    }

    @Test
    void missingEmployeeDoesNotCreateExperience() {
        Emp emp = employee("missing", "new");
        emp.setId(-1);
        // update 在员工不存在时抛的是业务异常 EmployeeException（由全局异常处理器转成 Result.error）
        assertThrows(org.example.exception.EmployeeException.class, () -> empService.update(emp));
        assertEquals(0, count("select count(*) from emp_expr where emp_id=?", -1));
    }

    private int count(String sql, Object value) {
        return jdbc.queryForObject(sql, Integer.class, value);
    }
}


