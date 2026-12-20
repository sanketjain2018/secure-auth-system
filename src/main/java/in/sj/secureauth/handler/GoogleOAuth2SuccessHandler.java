package in.sj.secureauth.handler;

import java.io.IOException;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.core.Authentication;
import org.springframework.security.oauth2.core.user.OAuth2User;
import org.springframework.security.web.authentication.AuthenticationSuccessHandler;
import org.springframework.stereotype.Component;
import org.springframework.web.util.UriComponentsBuilder;

import in.sj.secureauth.entity.User;
import in.sj.secureauth.repository.UserRepository;
import in.sj.secureauth.service.AuditLogService;
import in.sj.secureauth.service.OAuth2LoginCodeService;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

@Component
public class GoogleOAuth2SuccessHandler
        implements AuthenticationSuccessHandler {

    private final UserRepository userRepository;
    private final OAuth2LoginCodeService loginCodeService;
    private final AuditLogService auditLogService;
    private final String frontendUrl;

    public GoogleOAuth2SuccessHandler(
            UserRepository userRepository,
            OAuth2LoginCodeService loginCodeService,
            AuditLogService auditLogService,
            @Value("${app.frontend.url}") String frontendUrl) {

        this.userRepository = userRepository;
        this.loginCodeService = loginCodeService;
        this.auditLogService = auditLogService;
        this.frontendUrl = frontendUrl;
    }

    @Override
    public void onAuthenticationSuccess(
            HttpServletRequest request,
            HttpServletResponse response,
            Authentication authentication)
            throws IOException, ServletException {

        OAuth2User googleUser = (OAuth2User) authentication.getPrincipal();

        String email = googleUser.getAttribute("email");

        if (email == null || email.isBlank()) {
            response.sendError(
                    HttpServletResponse.SC_UNAUTHORIZED,
                    "Google account email is missing"
            );
            return;
        }

        User user = userRepository.findByEmail(email)
                .orElseThrow(() ->
                        new IllegalStateException(
                                "Authenticated Google user was not found"
                        )
                );

        if (!user.isEnabled() || !user.isEmailVerified()) {
            response.sendError(
                    HttpServletResponse.SC_FORBIDDEN,
                    "User account is not eligible for login"
            );
            return;
        }

        // Generate a short-lived, single-use login code.
        String code = loginCodeService.generateCode(user);

        // Record successful Google login.
        auditLogService.logEvent(
                user.getId(),
                user.getEmail(),
                "GOOGLE_LOGIN_SUCCESS",
                "User successfully logged in using Google OAuth2"
        );

        // Redirect to frontend with temporary code.
        String redirectUrl = UriComponentsBuilder
                .fromUriString(frontendUrl)
                .path("/oauth2/callback")
                .queryParam("code", code)
                .build()
                .encode()
                .toUriString();

        response.sendRedirect(redirectUrl);
    }
}