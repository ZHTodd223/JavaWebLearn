package org.example.exception;

/**
 * 员工相关的业务异常，例如登录失败、员工不存在等。
 *
 * 继承 RuntimeException（运行时异常）而非 Exception，原因：
 * 1. 业务异常属于可预期的流程分支，不需要强制调用方 try-catch 或写 throws；
 * 2. Spring 的 @Transactional 默认只对运行时异常回滚，用 RuntimeException 才能保证事务一致性。
 *
 * 该异常抛出后由 GlobalExceptionHandler 捕获，转换为 Result.error，
 * 异常里的 message 会原样返回给前端展示。
 */
public class EmployeeException extends RuntimeException {

    public EmployeeException(String message) {
        super(message);
    }
}
