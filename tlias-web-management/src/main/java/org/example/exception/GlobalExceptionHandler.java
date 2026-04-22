package org.example.exception;


import lombok.extern.slf4j.Slf4j;
import org.example.pojo.Result;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

@RestControllerAdvice
@Slf4j
public class GlobalExceptionHandler {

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
}
