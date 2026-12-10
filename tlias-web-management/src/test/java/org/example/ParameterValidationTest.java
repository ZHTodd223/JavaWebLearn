package org.example;

import org.example.exception.ClazzException;
import org.example.exception.DeptException;
import org.example.exception.EmployeeException;
import org.example.exception.EnrollmentException;
import org.example.exception.StudentException;
import org.example.pojo.Clazz;
import org.example.pojo.ClazzQueryParam;
import org.example.pojo.Dept;
import org.example.pojo.Emp;
import org.example.pojo.EmpQueryParam;
import org.example.pojo.EnrollmentCreateDTO;
import org.example.pojo.PageResult;
import org.example.pojo.Student;
import org.example.pojo.StudentQueryParam;
import org.example.service.ClazzService;
import org.example.service.DeptService;
import org.example.service.EmpService;
import org.example.service.EnrollmentService;
import org.example.service.StudentService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.condition.EnabledIfEnvironmentVariable;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;

import static org.junit.jupiter.api.Assertions.*;

/**
 * 参数校验用例：覆盖分页参数、报名参数、扣分参数以及员工/学员新增的必填项。
 * 全部走独立测试库（tlias_tx_test_*），被拒绝的请求不会写入任何数据，因此不需要清理。
 */
@SpringBootTest
@EnabledIfEnvironmentVariable(named = "ENROLLMENT_TEST_DB_URL", matches = ".+")
class ParameterValidationTest {

    @DynamicPropertySource
    static void database(DynamicPropertyRegistry registry) {
        String url = System.getenv("ENROLLMENT_TEST_DB_URL");
        if (url == null || !url.matches("jdbc:mysql://[^/?#]+/tlias_tx_test_[a-zA-Z0-9_]+(\\?.*)?")) {
            throw new IllegalArgumentException("ENROLLMENT_TEST_DB_URL must point to a dedicated tlias_tx_test_* schema");
        }
        registry.add("spring.datasource.url", () -> url);
        registry.add("spring.datasource.username", () -> System.getenv().getOrDefault("ENROLLMENT_TEST_DB_USERNAME", "root"));
        registry.add("spring.datasource.password", () -> System.getenv().getOrDefault("ENROLLMENT_TEST_DB_PASSWORD", ""));
    }

    @Autowired
    private StudentService studentService;
    @Autowired
    private EmpService empService;
    @Autowired
    private EnrollmentService enrollmentService;
    @Autowired
    private ClazzService clazzService;
    @Autowired
    private DeptService deptService;

    @Test
    void studentListWithoutPageParamsUsesDefaults() {
        // 回归用例：StudentQueryParam 之前没有默认值，不传分页参数会空指针
        StudentQueryParam param = new StudentQueryParam();

        PageResult<?> page = studentService.list(param);

        assertNotNull(page);
        assertNotNull(page.getRows());
        assertEquals(1, param.getPage());
        assertEquals(10, param.getPageSize());
    }

    @Test
    void studentListRejectsOutOfRangePaging() {
        assertThrows(StudentException.class, () -> studentService.list(param(0, 10)));
        assertThrows(StudentException.class, () -> studentService.list(param(1, 0)));
        assertThrows(StudentException.class, () -> studentService.list(param(1, 101)));
    }

    @Test
    void empListRejectsZeroPageSize() {
        // pageSize=0 会被 PageHelper 当成"不分页"，等于把整张表返回给前端
        EmpQueryParam param = new EmpQueryParam();
        param.setPageSize(0);

        assertThrows(EmployeeException.class, () -> empService.list(param));
    }

    @Test
    void enrollmentRejectsMissingIds() {
        EnrollmentCreateDTO onlyStudent = new EnrollmentCreateDTO();
        onlyStudent.setStudentId(1L);
        assertThrows(EnrollmentException.class, () -> enrollmentService.createEnrollment(onlyStudent));

        EnrollmentCreateDTO onlyCourse = new EnrollmentCreateDTO();
        onlyCourse.setCourseId(1L);
        assertThrows(EnrollmentException.class, () -> enrollmentService.createEnrollment(onlyCourse));
    }

    @Test
    void enrollmentRejectsStudentIdBeyondIntRange() {
        // 之前这里会在 Math.toIntExact 抛 ArithmeticException，变成"程序出错啦~"
        EnrollmentCreateDTO dto = new EnrollmentCreateDTO();
        dto.setCourseId(1L);
        dto.setStudentId((long) Integer.MAX_VALUE + 1);

        assertThrows(EnrollmentException.class, () -> enrollmentService.createEnrollment(dto));
    }

    @Test
    void violationRejectsNonPositiveScore() {
        // 扣分为 0 会凭空增加违纪次数，负数会把扣分减回去
        assertThrows(StudentException.class, () -> studentService.violation(1, 0));
        assertThrows(StudentException.class, () -> studentService.violation(1, -5));
    }

    @Test
    void violationRejectsMissingStudent() {
        // 更新影响 0 行不能静默当成成功
        assertThrows(StudentException.class, () -> studentService.violation(-1, 5));
    }

    @Test
    void empSaveRejectsBlankOrTooLongUsername() {
        Emp blank = new Emp();
        blank.setUsername("   ");
        blank.setName("测试");
        assertThrows(EmployeeException.class, () -> empService.save(blank));

        Emp tooLong = new Emp();
        tooLong.setUsername("u".repeat(101));
        tooLong.setName("测试");
        assertThrows(EmployeeException.class, () -> empService.save(tooLong));
    }

    @Test
    void studentAddRejectsBlankName() {
        Student student = new Student();
        student.setName("  ");

        assertThrows(StudentException.class, () -> studentService.add(student));
    }

    @Test
    void clazzListWithoutPageParamsUsesDefaults() {
        // 与员工、学员模块一致：查询串不传分页参数时也要能正常返回第一页
        ClazzQueryParam param = new ClazzQueryParam();

        PageResult<?> page = clazzService.list(param);

        assertNotNull(page.getRows());
        assertEquals(1, param.getPage());
        assertEquals(10, param.getPageSize());
    }

    @Test
    void clazzListRejectsOutOfRangePaging() {
        // pageSize=0 会被 PageHelper 当成"不分页"，等于把整张表返回给前端
        ClazzQueryParam zero = new ClazzQueryParam();
        zero.setPageSize(0);
        assertThrows(ClazzException.class, () -> clazzService.list(zero));

        ClazzQueryParam tooLarge = new ClazzQueryParam();
        tooLarge.setPageSize(101);
        assertThrows(ClazzException.class, () -> clazzService.list(tooLarge));
    }

    @Test
    void clazzAddRejectsBlankOrTooLongName() {
        // name 是 clazz 表唯一的非空字段，这里在入库前拦住，避免走到 SQL 报错
        Clazz blank = new Clazz();
        blank.setName("  ");
        assertThrows(ClazzException.class, () -> clazzService.add(blank));

        Clazz tooLong = new Clazz();
        tooLong.setName("班".repeat(101));
        assertThrows(ClazzException.class, () -> clazzService.add(tooLong));
    }

    @Test
    void deptAddRejectsBlankOrTooLongName() {
        Dept blank = new Dept();
        blank.setName(" ");
        assertThrows(DeptException.class, () -> deptService.add(blank));

        Dept tooLong = new Dept();
        tooLong.setName("部".repeat(101));
        assertThrows(DeptException.class, () -> deptService.add(tooLong));
    }

    @Test
    void empUpdateRejectsTooLongUsername() {
        // 修改员工时用户名的长度规则要和新增一致；校验在入库前完成
        Emp tooLong = new Emp();
        tooLong.setId(1);
        tooLong.setUsername("u".repeat(101));
        assertThrows(EmployeeException.class, () -> empService.update(tooLong));

        Emp blank = new Emp();
        blank.setId(1);
        blank.setUsername("   ");
        assertThrows(EmployeeException.class, () -> empService.update(blank));
    }

    private StudentQueryParam param(Integer page, Integer pageSize) {
        StudentQueryParam param = new StudentQueryParam();
        param.setPage(page);
        param.setPageSize(pageSize);
        return param;
    }
}
