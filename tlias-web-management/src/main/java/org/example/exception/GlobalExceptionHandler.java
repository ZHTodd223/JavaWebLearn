package org.example.exception;


import lombok.extern.slf4j.Slf4j;
import org.example.pojo.Result;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.dao.EmptyResultDataAccessException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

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
}
