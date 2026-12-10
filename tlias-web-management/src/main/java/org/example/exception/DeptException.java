package org.example.exception;

/**
 * 部门相关的业务异常，由全局异常处理器转换为 Result.error
 */
public class DeptException extends RuntimeException {
    public DeptException(String message) {
        super(message);
    }
}
