package org.example.aop;


import lombok.extern.slf4j.Slf4j;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.reflect.MethodSignature;
import org.example.mapper.OperateLogMapper;
import org.example.pojo.OperateLog;
import org.example.utils.CurrentHolder;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.lang.reflect.Method;
import java.time.LocalDateTime;
import java.util.Arrays;

@Slf4j
@Aspect
@Component
public class OperationLogAspect {

    @Autowired
    private OperateLogMapper operateLogMapper;

    @Around("@annotation(org.example.anno.Log)")
    public Object logOperation(ProceedingJoinPoint joinPoint) throws Throwable {
        long startTime = System.currentTimeMillis();
        
        // 获取方法签名
        MethodSignature signature = (MethodSignature) joinPoint.getSignature();
        Method method = signature.getMethod();
        
        // 获取 @Log 注解
        org.example.anno.Log logAnnotation = method.getAnnotation(org.example.anno.Log.class);
        
        OperateLog olog = new OperateLog();
        olog.setOperateTime(LocalDateTime.now());
        olog.setClassName(joinPoint.getTarget().getClass().getName());
        olog.setMethodName(method.getName());
        olog.setMethodParams(Arrays.toString(joinPoint.getArgs()));
        
        Object result = null;
        try {
            // 执行目标方法
            result = joinPoint.proceed();
            
            // 设置返回值
            olog.setReturnValue(result != null ? result.toString() : "void");
            
            return result;
        } catch (Throwable e) {
            // 记录异常信息
            olog.setReturnValue("Exception: " + e.getMessage());
            throw e;
        } finally {
            // 计算耗时
            long endTime = System.currentTimeMillis();
            long costTime = endTime - startTime;
            olog.setCostTime(costTime);
            
            // 设置操作人ID
            Integer currentUserId = getCurrentUserId();
            if (currentUserId != null) {
                olog.setOperateEmpId(currentUserId);
            }
            
            // 保存日志
            try {
                operateLogMapper.insert(olog);
                log.info("操作日志记录成功: {}", olog);
            } catch (Exception e) {
                log.error("操作日志记录失败", e);
            }
        }
    }

    private Integer getCurrentUserId() {
        return CurrentHolder.getCurrentId();
    }
}