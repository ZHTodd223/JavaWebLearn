package org.example.filtter;


import io.jsonwebtoken.Claims;
import jakarta.servlet.*;
import jakarta.servlet.annotation.WebFilter;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.extern.slf4j.Slf4j;
import org.example.utils.CurrentHolder;
import org.example.utils.JwtUtils;

import java.io.IOException;

@Slf4j
//@WebFilter(urlPatterns = "/*")
public class TokenFilter implements Filter {
    @Override
    public void doFilter(ServletRequest servletRequest, ServletResponse servletResponse, FilterChain filterChain) throws IOException, ServletException {
        HttpServletRequest request = (HttpServletRequest) servletRequest;
        HttpServletResponse response = (HttpServletResponse) servletResponse;

        // 获取请求路径
        String requestURI = request.getRequestURI();

        // 定义不需要验证token的路径
        if (isExcludedPath(requestURI)) {
            log.info("请求路径 {} 不需要验证token，直接放行", requestURI);
            filterChain.doFilter(request, response);
            return;
        }

        // 获取请求头中的token
        String token = request.getHeader("token");

        // 判断token是否存在
        if (token == null || token.isEmpty()) {
            log.info("令牌为空, 响应401");
            response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
            return;
        }

        // 校验token
        try {
            Claims claims = JwtUtils.parseToken(token);
            Integer empId = Integer.valueOf(claims.get("id").toString());
            CurrentHolder.setCurrentId(empId); // 存入当前用户ID
            log.info("当前登录员工ID: {}, 将其存入ThreadLocal", empId);
        } catch (Exception e) {
            log.info("令牌非法, 响应401");
            response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
            return;
        }

        try {
            // 校验通过，放行
            log.info("令牌合法, 放行");
            filterChain.doFilter(request, response);
        } finally {
            // 在finally块中清除ThreadLocal，确保无论发生什么情况都会清理
            CurrentHolder.remove();
        }
    }

    /**
     * 判断是否为不需要token验证的路径
     *
     * @param requestURI 请求路径
     * @return 是否需要排除
     */
    private boolean isExcludedPath(String requestURI) {
        return requestURI.contains("/login") ||
               requestURI.contains("/register") ||
               requestURI.startsWith("/css/") ||
               requestURI.startsWith("/js/") ||
               requestURI.startsWith("/images/") ||
               requestURI.startsWith("/fonts/") ||
               requestURI.equals("/") ||
               requestURI.endsWith(".ico");
    }
}
