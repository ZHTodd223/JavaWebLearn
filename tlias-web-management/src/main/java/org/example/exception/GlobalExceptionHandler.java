package org.example.exception;


import lombok.extern.slf4j.Slf4j;
import org.example.pojo.Result;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.bind.MissingServletRequestParameterException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;

@RestControllerAdvice
@Slf4j
public class GlobalExceptionHandler {

    @ExceptionHandler(CourseException.class)
    public Result handleCourseException(CourseException e) {
        return Result.error(e.getMessage());
    }

    @ExceptionHandler(EnrollmentException.class)
    public Result handleEnrollmentException(EnrollmentException e) {
        return Result.error(e.getMessage());
    }

    @ExceptionHandler(StudentException.class)
    public Result handleStudentException(StudentException e) {
        return Result.error(e.getMessage());
    }

    @ExceptionHandler(ClazzException.class)
    public Result handleClazzException(ClazzException e) {
        return Result.error(e.getMessage());
    }

    @ExceptionHandler(DeptException.class)
    public Result handleDeptException(DeptException e) {
        return Result.error(e.getMessage());
    }

    /**
     * 员工业务异常（登录失败、员工不存在等）。
     * 属于可预期的业务分支，message 是写给用户看的，直接返回即可，不必记录完整堆栈。
     */
    @ExceptionHandler(EmployeeException.class)
    public Result handleEmployeeException(EmployeeException e) {
        log.warn("员工业务异常：{}", e.getMessage());
        return Result.error(e.getMessage());
    }

    /**
     * 兜底处理器：所有没有被上面具体处理器匹配到的异常都会落到这里。
     * Spring 的匹配规则是"最具体优先"，所以这里不会抢走上面已登记的业务异常。
     * 完整堆栈只记进日志给开发者看，返回前端的是一句通用提示，避免把内部实现细节暴露出去。
     */
    @ExceptionHandler(Exception.class)
    public Result handleException(Exception e) {
        log.error("程序出错啦~ ", e);
        return Result.error("程序出错啦~");
    }

    @ExceptionHandler
    public Result handleDuplicateKeyException(DuplicateKeyException e) {
        log.error("出现重复数据异常: {}", e.getMessage());
        String msg = e.getMessage();
        // 提取 Duplicate entry 'xxx' for key 'yyy' 中的 xxx 部分
        int start = msg.indexOf("'");
        int end = msg.indexOf("'", start + 1);
        if (start != -1 && end != -1) {
            String duplicateValue = msg.substring(start + 1, end);
            return Result.error("【" + duplicateValue + "】已存在");
        }
        return Result.error("数据已存在");
    }

    /*
    删除班级的全局异常处理器
     */
    @ExceptionHandler(DeletionNotAllowedException.class)
    public Result handleDeletionNotAllowedException(DeletionNotAllowedException  e) {
        log.error(e.getMessage());
        return Result.error(e.getMessage());
    }

    /**
     * 数据完整性约束冲突（主要是外键约束，例如引用了不存在的部门/班级，或被关联数据阻止删除）。
     * DuplicateKeyException 是它的子类，会优先走上面的专属处理器，不会落到这里。
     * 异常消息里带表名、约束名和 SQL 片段，只写进日志，前端只回一句通用提示。
     */
    @ExceptionHandler(DataIntegrityViolationException.class)
    public Result handleDataIntegrityViolationException(DataIntegrityViolationException e) {
        log.error("数据完整性约束冲突", e);
        return Result.error("数据关联或约束冲突，操作未完成");
    }

    /**
     * 请求体不是合法 JSON，或字段类型对不上（例如 status 传了 "abc"）。
     * 属于客户端参数问题，返回可读提示，不暴露解析器内部细节。
     */
    @ExceptionHandler(HttpMessageNotReadableException.class)
    public Result handleHttpMessageNotReadableException(HttpMessageNotReadableException e) {
        log.warn("请求体解析失败：{}", e.getMessage());
        return Result.error("请求参数格式不正确");
    }

    /**
     * 路径变量或查询参数类型转换失败，例如 /courses/abc 里的 id。
     */
    @ExceptionHandler(MethodArgumentTypeMismatchException.class)
    public Result handleMethodArgumentTypeMismatchException(MethodArgumentTypeMismatchException e) {
        log.warn("参数类型不匹配，参数名：{}，值：{}", e.getName(), e.getValue());
        return Result.error("参数【" + e.getName() + "】格式不正确");
    }

    /**
     * 缺少必填的查询参数，例如 DELETE /emps 没有带 ids。
     */
    @ExceptionHandler(MissingServletRequestParameterException.class)
    public Result handleMissingServletRequestParameterException(MissingServletRequestParameterException e) {
        log.warn("缺少必填参数：{}", e.getParameterName());
        return Result.error("缺少必填参数【" + e.getParameterName() + "】");
    }
}
