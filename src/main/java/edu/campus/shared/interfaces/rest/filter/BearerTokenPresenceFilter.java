package edu.campus.shared.interfaces.rest.filter;

import com.fasterxml.jackson.databind.ObjectMapper;
import edu.campus.shared.application.response.ApiErrorResponse;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.nio.charset.StandardCharsets;

/**
 * 第4章最小访问边界：只检查受控申请接口是否携带 Bearer token。
 *
 * 该过滤器不解析 token、不校验 token 真伪、不处理角色权限，
 * 只用于把“公告公开、申请受控”的最小边界落到工程中。
 */
@Component
public class BearerTokenPresenceFilter extends OncePerRequestFilter {

    private static final String PROTECTED_PREFIX = "/api/v1/requests";
    private static final String BEARER_PREFIX = "Bearer ";

    private final ObjectMapper objectMapper;

    public BearerTokenPresenceFilter(ObjectMapper objectMapper) {
        this.objectMapper = objectMapper;
    }

    @Override
    protected boolean shouldNotFilter(HttpServletRequest request) {
        return !request.getRequestURI().startsWith(PROTECTED_PREFIX);
    }

    @Override
    protected void doFilterInternal(
            HttpServletRequest request,
            HttpServletResponse response,
            FilterChain filterChain
    ) throws ServletException, IOException {
        if (hasBearerToken(request)) {
            filterChain.doFilter(request, response);
            return;
        }

        ApiErrorResponse body = ApiErrorResponse.of(
                "AUTH_TOKEN_REQUIRED",
                "申请相关接口需要携带 Authorization: Bearer <token> 认证头",
                request.getRequestURI()
        );
        response.setStatus(HttpStatus.UNAUTHORIZED.value());
        response.setCharacterEncoding(StandardCharsets.UTF_8.name());
        response.setContentType(MediaType.APPLICATION_JSON_VALUE);
        response.getWriter().write(objectMapper.writeValueAsString(body));
    }

    private boolean hasBearerToken(HttpServletRequest request) {
        String authorization = request.getHeader(HttpHeaders.AUTHORIZATION);
        if (authorization == null || !authorization.startsWith(BEARER_PREFIX)) {
            return false;
        }
        String token = authorization.substring(BEARER_PREFIX.length()).trim();
        return !token.isEmpty();
    }
}
