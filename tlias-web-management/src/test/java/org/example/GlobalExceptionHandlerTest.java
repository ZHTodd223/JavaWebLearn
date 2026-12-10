package org.example;

import org.example.exception.ClazzException;
import org.example.exception.DeptException;
import org.example.exception.GlobalExceptionHandler;
import org.example.pojo.Result;
import org.junit.jupiter.api.Test;
import org.springframework.core.MethodParameter;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.bind.MissingServletRequestParameterException;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;

import java.lang.reflect.Method;

import static org.junit.jupiter.api.Assertions.*;

/**
 * 全局异常处理器的响应内容检查。
 * 重点不是"能不能捕获"，而是"返回给前端的内容里有没有内部细节"：
 * SQL 语句、表名、约束名、异常的 Java 类名都不应该出现在 msg 里。
 */
class GlobalExceptionHandlerTest {

    private final GlobalExceptionHandler handler = new GlobalExceptionHandler();

    @Test
    void foreignKeyConflictDoesNotLeakSqlOrSchema() {
        // 模拟 MyBatis 包装后的外键约束异常，消息里带有表名和 SQL 片段
        DataIntegrityViolationException raw = new DataIntegrityViolationException(
                "Cannot add or update a child row: a foreign key constraint fails "
                        + "(`tlias`.`emp`, CONSTRAINT `fk_emp_dept` FOREIGN KEY (`dept_id`) REFERENCES `dept` (`id`))");

        Result result = handler.handleDataIntegrityViolationException(raw);

        assertEquals(0, result.getCode());
        assertEquals("数据关联或约束冲突，操作未完成", result.getMsg());
        assertFalse(result.getMsg().toLowerCase().contains("sql"));
        assertFalse(result.getMsg().contains("foreign"));
        assertFalse(result.getMsg().contains("tlias.emp"));
    }

    @Test
    void unreadableBodyReturnsReadableMessage() {
        Result result = handler.handleHttpMessageNotReadableException(
                new HttpMessageNotReadableException("JSON parse error: Unexpected character", (Throwable) null));

        assertEquals(0, result.getCode());
        assertEquals("请求参数格式不正确", result.getMsg());
    }

    @Test
    void typeMismatchNamesTheParameterOnly() throws Exception {
        Method method = GlobalExceptionHandlerTest.class.getDeclaredMethod("sample", Integer.class);
        MethodArgumentTypeMismatchException raw = new MethodArgumentTypeMismatchException(
                "abc", Integer.class, "id", new MethodParameter(method, 0), null);

        Result result = handler.handleMethodArgumentTypeMismatchException(raw);

        assertEquals(0, result.getCode());
        assertTrue(result.getMsg().contains("id"));
        // 不能把 requiredType、异常的类名或堆栈带出去
        assertFalse(result.getMsg().contains("java."));
        assertFalse(result.getMsg().contains("Integer"));
    }

    @Test
    void missingParameterIsReportedByName() {
        Result result = handler.handleMissingServletRequestParameterException(
                new MissingServletRequestParameterException("ids", "List"));

        assertEquals(0, result.getCode());
        assertTrue(result.getMsg().contains("ids"));
    }

    @Test
    void fallbackHidesInternalMessage() {
        // 兜底处理器面对未知异常时，只能回通用提示
        Result result = handler.handleException(new IllegalStateException(
                "SQL: select * from emp where password = 'x'"));

        assertEquals(0, result.getCode());
        assertEquals("程序出错啦~", result.getMsg());
        assertFalse(result.getMsg().contains("select"));
    }

    @Test
    void clazzAndDeptBusinessExceptionsKeepTheirMessage() {
        // 新加的两个业务异常必须各自有处理器，否则会落到兜底变成"程序出错啦~"
        Result clazz = handler.handleClazzException(new ClazzException("班级名称去除首尾空格后长度必须为1到100"));
        Result dept = handler.handleDeptException(new DeptException("部门名称去除首尾空格后长度必须为1到100"));

        assertEquals(0, clazz.getCode());
        assertEquals("班级名称去除首尾空格后长度必须为1到100", clazz.getMsg());
        assertEquals(0, dept.getCode());
        assertEquals("部门名称去除首尾空格后长度必须为1到100", dept.getMsg());
    }

    /** 仅用于给 MethodParameter 提供一个占位的形参。 */
    @SuppressWarnings("unused")
    private static void sample(Integer id) {
    }
}
