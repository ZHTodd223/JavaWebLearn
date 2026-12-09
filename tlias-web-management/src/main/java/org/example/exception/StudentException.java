package org.example.exception;

/**
 * 学员相关的业务异常，由全局异常处理器转换为 Result.error
 */
public class StudentException extends RuntimeException {
    public StudentException(String message) {
        super(message);
    }
}
