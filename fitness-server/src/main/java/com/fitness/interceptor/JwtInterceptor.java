package com.fitness.interceptor;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fitness.annotation.RequireRole;
import com.fitness.common.R;
import com.fitness.util.JwtUtil;
import com.fitness.util.RedisKeyUtil;
import com.fitness.util.UserContext;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.JwtException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.http.HttpMethod;
import org.springframework.stereotype.Component;
import org.springframework.web.method.HandlerMethod;
import org.springframework.web.servlet.HandlerInterceptor;

import java.nio.charset.StandardCharsets;
import java.util.Arrays;

/**
 * JWT 拦截器：校验签名、有效期、Token 版本号（Redis）与 @RequireRole 角色。
 */
@Component
public class JwtInterceptor implements HandlerInterceptor {

    private static final Logger log = LoggerFactory.getLogger(JwtInterceptor.class);

    private final JwtUtil jwtUtil;
    private final StringRedisTemplate redisTemplate;
    private final ObjectMapper objectMapper;

    public JwtInterceptor(JwtUtil jwtUtil, StringRedisTemplate redisTemplate, ObjectMapper objectMapper) {
        this.jwtUtil = jwtUtil;
        this.redisTemplate = redisTemplate;
        this.objectMapper = objectMapper;
    }

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) throws Exception {
        // 预检请求直接放行
        if (HttpMethod.OPTIONS.matches(request.getMethod())) {
            return true;
        }
        if (!(handler instanceof HandlerMethod handlerMethod)) {
            return true;
        }

        String token = resolveToken(request);
        if (token == null) {
            writeError(response, 401, "未登录或登录已过期");
            return false;
        }

        Claims claims;
        try {
            claims = jwtUtil.parse(token);
        } catch (JwtException | IllegalArgumentException e) {
            writeError(response, 401, "登录状态已失效，请重新登录");
            return false;
        }

        Long userId = jwtUtil.getUserId(claims);
        String role = jwtUtil.getRole(claims);
        Integer tokenVer = jwtUtil.getVer(claims);

        // Token 版本号校验：改密/退出后旧 Token 立即失效
        String verKey = RedisKeyUtil.tokenVer(role, userId);
        String redisVer = redisTemplate.opsForValue().get(verKey);
        int currentVer = redisVer == null ? 1 : Integer.parseInt(redisVer);
        if (tokenVer == null || tokenVer != currentVer) {
            writeError(response, 401, "登录状态已失效，请重新登录");
            return false;
        }

        // 角色校验
        RequireRole requireRole = handlerMethod.getMethodAnnotation(RequireRole.class);
        if (requireRole == null) {
            requireRole = handlerMethod.getBeanType().getAnnotation(RequireRole.class);
        }
        if (requireRole != null && Arrays.stream(requireRole.value()).noneMatch(r -> r.equals(role))) {
            writeError(response, 403, "无权限访问");
            return false;
        }

        UserContext.set(userId, role);
        return true;
    }

    @Override
    public void afterCompletion(HttpServletRequest request, HttpServletResponse response, Object handler, Exception ex) {
        UserContext.clear();
    }

    private String resolveToken(HttpServletRequest request) {
        String header = request.getHeader("Authorization");
        if (header != null && header.startsWith("Bearer ")) {
            String token = header.substring(7).trim();
            return token.isEmpty() ? null : token;
        }
        String token = request.getHeader("token");
        return token == null || token.isBlank() ? null : token.trim();
    }

    private void writeError(HttpServletResponse response, int code, String msg) throws Exception {
        response.setStatus(code);
        response.setCharacterEncoding(StandardCharsets.UTF_8.name());
        response.setContentType("application/json;charset=UTF-8");
        response.getWriter().write(objectMapper.writeValueAsString(R.fail(code, msg)));
        log.debug("拦截请求：code={} msg={}", code, msg);
    }
}
