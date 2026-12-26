package com.campus.lostfound.security;

import com.campus.lostfound.common.ApiResponse;
import com.campus.lostfound.entity.User;
import com.campus.lostfound.repository.UserRepository;
import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.web.method.HandlerMethod;
import org.springframework.web.servlet.HandlerInterceptor;

import java.nio.charset.StandardCharsets;

/**
 * 轻量级鉴权拦截器：
 * 1. 校验 Bearer Token，加载当前登录用户；
 * 2. 对公开的查询接口放行；
 * 3. 校验 @AdminOnly 管理员权限。
 */
@Component
public class AuthInterceptor implements HandlerInterceptor {

    private final JwtUtil jwtUtil;
    private final UserRepository userRepository;
    private final ObjectMapper objectMapper;

    public AuthInterceptor(JwtUtil jwtUtil, UserRepository userRepository, ObjectMapper objectMapper) {
        this.jwtUtil = jwtUtil;
        this.userRepository = userRepository;
        this.objectMapper = objectMapper;
    }

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) throws Exception {
        if ("OPTIONS".equalsIgnoreCase(request.getMethod())) {
            return true;
        }

        String path = request.getRequestURI();
        String method = request.getMethod();
        boolean publicEndpoint = isPublicEndpoint(method, path);

        String authorization = request.getHeader("Authorization");
        if (authorization != null && authorization.startsWith("Bearer ")) {
            String token = authorization.substring(7);
            try {
                Long userId = jwtUtil.parseUserId(token);
                User user = userRepository.findById(userId).orElse(null);
                if (user == null || !user.isEnabled()) {
                    if (!publicEndpoint) {
                        writeError(response, HttpServletResponse.SC_UNAUTHORIZED, "登录状态已失效，请重新登录");
                        return false;
                    }
                } else {
                    AuthContext.set(new CurrentUser(user.getId(), user.getUsername(), user.getNickname(), user.getRole()));
                }
            } catch (Exception e) {
                if (!publicEndpoint) {
                    writeError(response, HttpServletResponse.SC_UNAUTHORIZED, "登录已过期，请重新登录");
                    return false;
                }
            }
        }

        if (AuthContext.get() == null && !publicEndpoint) {
            writeError(response, HttpServletResponse.SC_UNAUTHORIZED, "请先登录后再操作");
            return false;
        }

        if (handler instanceof HandlerMethod handlerMethod) {
            boolean adminOnly = handlerMethod.getMethodAnnotation(AdminOnly.class) != null
                    || handlerMethod.getBeanType().getAnnotation(AdminOnly.class) != null;
            if (adminOnly) {
                CurrentUser currentUser = AuthContext.get();
                if (currentUser == null) {
                    writeError(response, HttpServletResponse.SC_UNAUTHORIZED, "请先登录后再操作");
                    return false;
                }
                if (!currentUser.isAdmin()) {
                    writeError(response, HttpServletResponse.SC_FORBIDDEN, "无权限执行该操作，仅管理员可用");
                    return false;
                }
            }
        }
        return true;
    }

    @Override
    public void afterCompletion(HttpServletRequest request, HttpServletResponse response, Object handler, Exception ex) {
        AuthContext.clear();
    }

    private boolean isPublicEndpoint(String method, String path) {
        if (path.equals("/api/auth/login") || path.equals("/api/auth/register")) {
            return true;
        }
        if ("GET".equalsIgnoreCase(method)) {
            if (path.equals("/api/items") || path.matches("/api/items/\\d+")) {
                return true;
            }
            if (path.equals("/api/categories")) {
                return true;
            }
            if (path.equals("/api/statistics/overview")) {
                return true;
            }
            if (path.equals("/api/announcements")) {
                return true;
            }
        }
        return false;
    }

    private void writeError(HttpServletResponse response, int status, String message) throws Exception {
        response.setStatus(status);
        response.setCharacterEncoding(StandardCharsets.UTF_8.name());
        response.setContentType(MediaType.APPLICATION_JSON_VALUE);
        response.getWriter().write(objectMapper.writeValueAsString(ApiResponse.error(status, message)));
    }
}
