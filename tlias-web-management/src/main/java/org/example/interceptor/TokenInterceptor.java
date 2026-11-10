package org.example.interceptor;

import io.jsonwebtoken.Claims;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.extern.slf4j.Slf4j;
import org.example.utils.CurrentHolder;
import org.example.utils.JwtUtils;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerInterceptor;


/**
 * 令牌校验拦截器
 * 注意：由于已经有 TokenFilter 进行 token 校验，此拦截器可以作为备用或用于其他业务逻辑
 */
//@Component
@Slf4j
public class TokenInterceptor implements HandlerInterceptor{
    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) throws Exception {
        // 获取请求路径
        String requestURI = request.getRequestURI();
        
        // 如果已经通过 Filter 设置了 CurrentHolder，这里可以直接使用
        Integer currentId = CurrentHolder.getCurrentId();
        if (currentId != null) {
            log.info("当前用户ID: {}", currentId);
            return true;
        }

        // 备用方案：如果没有通过 Filter 设置，则在这里解析 token
        String token = request.getHeader("token");
        log.info("当前请求的令牌：{}", token);

        // 判断令牌是否存在或者是否为空
        if (token == null || token.isEmpty()) {
            log.info("请求头中不存在token");
            response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
            return false;
        }

        // 解析令牌
        try {
            Claims claims = JwtUtils.parseToken(token);
            Integer empId = Integer.valueOf(claims.get("id").toString());
            CurrentHolder.setCurrentId(empId);
            log.info("令牌解析成功，当前用户ID: {}", empId);
        } catch (Exception e) {
            log.error("令牌解析失败", e);
            response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
            return false;
        }

        // 检验通过，放行
        return true;
    }

    @Override
    public void afterCompletion(HttpServletRequest request, HttpServletResponse response, Object handler, Exception ex) throws Exception {
        // 清理 ThreadLocal
        CurrentHolder.remove();
        log.debug("清理 ThreadLocal 数据");
    }
}
