package in.sj.secureauth.filter;

import java.io.IOException;
import java.time.Instant;
import java.util.Map;

import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import in.sj.secureauth.service.RateLimitService;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import tools.jackson.databind.ObjectMapper;

@Component
public class RateLimitFilter extends OncePerRequestFilter {

    private final RateLimitService rateLimitService;
    private final ObjectMapper objectMapper;

    public RateLimitFilter(
            RateLimitService rateLimitService,
            ObjectMapper objectMapper) {

        this.rateLimitService = rateLimitService;
        this.objectMapper = objectMapper;
    }

    @Override
    protected boolean shouldNotFilter(HttpServletRequest request) {

        String path = request.getRequestURI();

        return !(
                path.equals("/api/auth/login")
                || path.equals("/api/auth/forgot-password")
                || path.equals("/api/auth/resend-verification")
        );
    }

    @Override
    protected void doFilterInternal(
            HttpServletRequest request,
            HttpServletResponse response,
            FilterChain filterChain)
            throws ServletException, IOException {

        String path = request.getRequestURI();

        int maxRequests;

        if (path.equals("/api/auth/login")) {

            maxRequests = 5;

        } else {

            maxRequests = 3;
        }

        String clientIp = getClientIp(request);

        boolean allowed = rateLimitService.isAllowed(
                clientIp,
                path,
                maxRequests
        );

        if (!allowed) {

            response.setStatus(HttpStatus.TOO_MANY_REQUESTS.value());

            response.setContentType(MediaType.APPLICATION_JSON_VALUE);

            response.setCharacterEncoding("UTF-8");

            Map<String, Object> errorResponse = Map.of(
                    "timestamp", Instant.now().toString(),
                    "status", 429,
                    "error", "Too Many Requests",
                    "message", "Too many requests. Please try again later.",
                    "path", path
            );

            objectMapper.writeValue(
                    response.getWriter(),
                    errorResponse
            );

            return;
        }

        filterChain.doFilter(request, response);
    }

    // Get client IP address
    private String getClientIp(HttpServletRequest request) {

        return request.getRemoteAddr();
    }
}