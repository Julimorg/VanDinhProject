package com.example.security.filter;

import com.example.persistence.enumTable.TokenType;
import com.example.security.config.JwtAuthenticationEntryPoint;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.oauth2.server.resource.InvalidBearerTokenException;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationToken;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;

/**
 * Chạy sau BearerTokenAuthenticationFilter: chỉ access token được dùng để gọi API.
 * Ngoại lệ duy nhất là GET /api/v1/auth/refresh-token, nơi client gửi refresh token.
 */
public class AccessTokenTypeFilter extends OncePerRequestFilter {

    private static final String REFRESH_TOKEN_PATH = "/api/v1/auth/refresh-token";

    private final JwtAuthenticationEntryPoint entryPoint = new JwtAuthenticationEntryPoint();

    @Override
    protected void doFilterInternal(HttpServletRequest request,
                                    HttpServletResponse response,
                                    FilterChain filterChain) throws ServletException, IOException {

        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();

        if (authentication instanceof JwtAuthenticationToken jwtAuth
                && !TokenType.ACCESS_TOKEN.name().equals(jwtAuth.getToken().getClaimAsString("token_type"))
                && !isRefreshRequest(request)) {
            SecurityContextHolder.clearContext();
            entryPoint.commence(request, response, new InvalidBearerTokenException("Access token required"));
            return;
        }

        filterChain.doFilter(request, response);
    }

    private boolean isRefreshRequest(HttpServletRequest request) {
        return "GET".equals(request.getMethod())
                && request.getRequestURI().equals(request.getContextPath() + REFRESH_TOKEN_PATH);
    }
}
