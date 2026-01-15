package com.enterprise.config;

import com.enterprise.security.JwtUtil;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.filter.OncePerRequestFilter;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.util.Collections;

public class JwtAuthFilter extends OncePerRequestFilter {
    @Override
    protected void doFilterInternal(HttpServletRequest request,
                                    HttpServletResponse response,
                                    FilterChain filterChain) throws ServletException, IOException {

        String path = request.getRequestURI();

        // 判断是否是白名单路径（不强制要求 token）
        boolean isPublicPath = path.startsWith("/api/public")
                || path.startsWith("/api/doc.html")
                || path.startsWith("/api/v3")
                || path.startsWith("/api/webjars")
                || path.startsWith("/api/swagger-ui")
                || path.equals("/api/user/login")
                || path.equals("/api/user/create2");

        String auth = request.getHeader("Authorization");

        // 如果有 token，不管什么路径都尝试解析
        if (auth != null && auth.startsWith("Bearer ")) {
            String token = auth.substring(7);
            try {
                Long userId = JwtUtil.getUserId(token);
                String username = JwtUtil.parseToken(token);

                // 放入 request（兼容你原来的写法）
                request.setAttribute("userId", userId);
                request.setAttribute("username", username);

                // 放入 SecurityContext（Spring Security 标准做法）
                UsernamePasswordAuthenticationToken authentication =
                        new UsernamePasswordAuthenticationToken(userId, null, Collections.emptyList());
                SecurityContextHolder.getContext().setAuthentication(authentication);

                filterChain.doFilter(request, response);
                return;
            } catch (Exception e) {
                // token 解析失败
                if (!isPublicPath) {
                    response.setStatus(401);
                    response.setContentType("application/json;charset=UTF-8");
                    response.getWriter().write("{\"code\":401,\"message\":\"Token无效或已过期\"}");
                    return;
                }
                // public 路径 token 无效也放行，只是没有用户信息
            }
        }

        // 没有 token 的情况
        if (!isPublicPath) {
            // 非 public 路径，必须有 token
            response.setStatus(401);
            response.setContentType("application/json;charset=UTF-8");
            response.getWriter().write("{\"code\":401,\"message\":\"未登录或Token缺失\"}");
            return;
        }

        // public 路径，没 token 也放行
        filterChain.doFilter(request, response);
    }
}
