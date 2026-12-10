package org.example.exception;

/**
 * 班级相关的业务异常，由全局异常处理器转换为 Result.error
 */
public class ClazzException extends RuntimeException {
    public ClazzException(String message) {
        super(message);
    }
}
