package com.csx.chinsesculture.interceptor;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerInterceptor;

import java.util.HashMap;
import java.util.Map;

@Component
public class AuthInterceptor implements HandlerInterceptor {
    
    private static final Map<String, Integer> tokenMap = new HashMap<>();
    
    public static void addToken(String token, Integer userId) {
        tokenMap.put(token, userId);
    }
    
    public static Integer getUserId(String token) {
        return tokenMap.get(token);
    }
    
    public static void removeToken(String token) {
        tokenMap.remove(token);
    }
    
    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) throws Exception {
        String token = request.getHeader("Authorization");
        
        // 允许登录接口通过
        String uri = request.getRequestURI();
        if (uri.contains("/api/auth/login")) {
            return true;
        }
        
        // 验证token
        if (token != null && token.startsWith("Bearer ")) {
            token = token.substring(7);
            Integer userId = getUserId(token);
            if (userId != null) {
                return true;
            }
        }
        
        response.setStatus(401);
        response.setContentType("application/json;charset=UTF-8");
        response.getWriter().write("{\"code\":401,\"message\":\"请先登录\"}");
        return false;
    }
}
