package com.hmap.config;

import com.hmap.util.JwtUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.web.authentication.WebAuthenticationDetailsSource;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import javax.servlet.FilterChain;
import javax.servlet.ServletException;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;

/**
 * JWT认证过滤器
 */
@Component
public class JwtAuthenticationFilter extends OncePerRequestFilter {
    
    private static final Logger logger = LoggerFactory.getLogger(JwtAuthenticationFilter.class);
    
    @Autowired
    private JwtUtil jwtUtil;
    
    @Autowired
    private UserDetailsService userDetailsService;
    
    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, 
                                  FilterChain filterChain) throws ServletException, IOException {
        
        final String authorizationHeader = request.getHeader("Authorization");
        logger.info("请求路径: {}, Authorization头: {}", request.getRequestURI(), authorizationHeader);
        
        // 检查是否是登录相关的请求，如果是则直接放行
        String requestURI = request.getRequestURI();
        if (requestURI.startsWith("/auth/") || requestURI.startsWith("/api/auth/") ||
            requestURI.startsWith("/files/download/") || requestURI.startsWith("/error") ||
            requestURI.startsWith("/actuator/") || requestURI.startsWith("/swagger-ui/") ||
            requestURI.startsWith("/v3/api-docs/")) {
            filterChain.doFilter(request, response);
            return;
        }
        
        String username = null;
        String jwt = null;
        
        if (authorizationHeader != null && authorizationHeader.startsWith("Bearer ")) {
            jwt = authorizationHeader.substring(7);
            logger.info("提取到JWT token: {}", jwt.substring(0, Math.min(20, jwt.length())) + "...");
            try {
                username = jwtUtil.getUsernameFromToken(jwt);
                logger.info("从JWT中解析到用户名: {}", username);
            } catch (Exception e) {
                logger.error("JWT token解析失败", e);
                // JWT解析失败，重定向到登录页面
                response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
                response.setContentType("application/json;charset=UTF-8");
                response.getWriter().write("{\"code\":401,\"message\":\"登录已过期，请重新登录\",\"data\":null}");
                return;
            }
        } else {
            logger.warn("未找到有效的Authorization头或格式不正确");
            // 没有Authorization头，重定向到登录页面
            response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
            response.setContentType("application/json;charset=UTF-8");
            response.getWriter().write("{\"code\":401,\"message\":\"请先登录\",\"data\":null}");
            return;
        }
        
        if (username != null && SecurityContextHolder.getContext().getAuthentication() == null) {
            logger.info("尝试加载用户详情: {}", username);
            try {
                UserDetails userDetails = this.userDetailsService.loadUserByUsername(username);
                logger.info("用户详情加载成功: {}", userDetails.getUsername());
                
                // 使用原始用户名进行JWT验证，而不是UserDetails中的用户名
                if (jwtUtil.validateToken(jwt, username)) {
                    logger.info("JWT token验证成功，设置认证信息");
                    UsernamePasswordAuthenticationToken authToken = 
                        new UsernamePasswordAuthenticationToken(userDetails, null, userDetails.getAuthorities());
                    authToken.setDetails(new WebAuthenticationDetailsSource().buildDetails(request));
                    SecurityContextHolder.getContext().setAuthentication(authToken);
                    logger.info("认证信息已设置到SecurityContext");
                } else {
                    logger.warn("JWT token验证失败 - 原始用户名: {}, UserDetails用户名: {}", username, userDetails.getUsername());
                    // JWT验证失败，重定向到登录页面
                    response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
                    response.setContentType("application/json;charset=UTF-8");
                    response.getWriter().write("{\"code\":401,\"message\":\"登录已过期，请重新登录\",\"data\":null}");
                    return;
                }
            } catch (Exception e) {
                logger.error("加载用户详情失败", e);
                // 用户不存在，重定向到登录页面
                response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
                response.setContentType("application/json;charset=UTF-8");
                response.getWriter().write("{\"code\":401,\"message\":\"用户不存在，请重新登录\",\"data\":null}");
                return;
            }
        } else {
            logger.warn("用户名为空或已存在认证信息");
            // 用户名为空，重定向到登录页面
            response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
            response.setContentType("application/json;charset=UTF-8");
            response.getWriter().write("{\"code\":401,\"message\":\"请先登录\",\"data\":null}");
            return;
        }
        
        filterChain.doFilter(request, response);
    }
}
