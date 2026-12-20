package in.sj.secureauth.controller;

import in.sj.secureauth.dto.auth.ForgotPasswordRequest;
import in.sj.secureauth.dto.auth.ResetPasswordRequest;
import in.sj.secureauth.service.PasswordResetService;
import java.util.Map;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import in.sj.secureauth.dto.auth.LoginRequest;
import in.sj.secureauth.dto.auth.LoginResponse;
import in.sj.secureauth.dto.auth.LogoutRequest;
import in.sj.secureauth.dto.auth.RefreshTokenRequest;
import in.sj.secureauth.dto.auth.RegisterRequest;
import in.sj.secureauth.dto.auth.RegisterResponse;
import in.sj.secureauth.dto.auth.ResendVerificationRequest;
import in.sj.secureauth.service.AuthService;
import in.sj.secureauth.service.EmailVerificationService;

import jakarta.validation.Valid;
import in.sj.secureauth.dto.auth.OAuth2ExchangeRequest;
import in.sj.secureauth.entity.User;
import in.sj.secureauth.service.JwtService;
import in.sj.secureauth.service.RefreshTokenService;
import in.sj.secureauth.service.OAuth2LoginCodeService;


@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private final AuthService authService;
    private final EmailVerificationService emailVerificationService;
    private final PasswordResetService passwordResetService;
    private final OAuth2LoginCodeService oauth2LoginCodeService;
    private final JwtService jwtService;
    private final RefreshTokenService refreshTokenService;
  
    public AuthController(
            AuthService authService,
            EmailVerificationService emailVerificationService,
            PasswordResetService passwordResetService,
            OAuth2LoginCodeService oauth2LoginCodeService,
            JwtService jwtService,
            RefreshTokenService refreshTokenService) {

        this.authService = authService;
        this.emailVerificationService = emailVerificationService;
        this.passwordResetService = passwordResetService;
        this.oauth2LoginCodeService = oauth2LoginCodeService;
        this.jwtService = jwtService;
        this.refreshTokenService = refreshTokenService;
    }

    // REGISTER
    @PostMapping("/register")
    public ResponseEntity<RegisterResponse> register(
            @Valid @RequestBody RegisterRequest request) {

        RegisterResponse response =
                authService.register(request);

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(response);
    }

    // LOGIN
    @PostMapping("/login")
    public ResponseEntity<LoginResponse> login(
            @Valid @RequestBody LoginRequest request) {

        return ResponseEntity.ok(
                authService.login(request)
        );
    }

    // REFRESH TOKEN
    @PostMapping("/refresh")
    public ResponseEntity<LoginResponse> refresh(
            @Valid @RequestBody RefreshTokenRequest request) {

        return ResponseEntity.ok(
                authService.refresh(request.getRefreshToken())
        );
    }

    // LOGOUT
    @PostMapping("/logout")
    public ResponseEntity<Map<String, String>> logout(
            @Valid @RequestBody LogoutRequest request) {

        authService.logout(request.getRefreshToken());

        return ResponseEntity.ok(
                Map.of("message", "Logout successful")
        );
    }

    // VERIFY EMAIL
    @GetMapping("/verify-email")
    public ResponseEntity<Map<String, String>> verifyEmail(
            @RequestParam String token) {

        emailVerificationService.verifyEmail(token);

        return ResponseEntity.ok(
                Map.of("message", "Email verified successfully")
        );
    }

    // RESEND VERIFICATION EMAIL
    @PostMapping("/resend-verification")
    public ResponseEntity<Map<String, String>> resendVerification(
            @Valid @RequestBody ResendVerificationRequest request) {

        authService.resendVerificationEmail(request.getEmail());

        return ResponseEntity.ok(
                Map.of(
                    "message",
                    "If the account exists and is not verified, a verification email has been sent."
                )
        );
    }
    
    
	/* forget password */

    @PostMapping("/forgot-password")
    public ResponseEntity<Map<String, String>> forgotPassword(
            @Valid @RequestBody ForgotPasswordRequest request) {

        passwordResetService.forgotPassword(request.getEmail());

        return ResponseEntity.ok(
                Map.of(
                        "message",
                        "If the account exists and is verified, a password reset email has been sent."
                )
        );
    }

	/* reset password */
    
    @PostMapping("/reset-password")
    public ResponseEntity<Map<String, String>> resetPassword(
            @Valid @RequestBody ResetPasswordRequest request) {

        passwordResetService.resetPassword(
                request.getToken(),
                request.getNewPassword()
        );

        return ResponseEntity.ok(
                Map.of("message", "Password reset successfully")
        );
    }

 // GOOGLE OAUTH2 TOKEN EXCHANGE
    @PostMapping("/oauth2/exchange")
    public ResponseEntity<LoginResponse> exchangeGoogleCode(
            @Valid @RequestBody OAuth2ExchangeRequest request) {

        // Validate and consume temporary Google login code.
        User user = oauth2LoginCodeService.consumeCode(
                request.getCode()
        );

        // Generate existing JWT access token.
        String accessToken = jwtService.generateAccessToken(user);

        // Generate existing refresh token.
        String refreshToken = refreshTokenService.createRefreshToken(user);

        // Build existing LoginResponse.
        LoginResponse response = new LoginResponse();

        response.setUserId(user.getId());
        response.setFullName(user.getFullName());
        response.setEmail(user.getEmail());
        response.setRole(user.getRole());
        response.setAccessToken(accessToken);
        response.setRefreshToken(refreshToken);
        response.setTokenType("Bearer");
        response.setMessage("Google login successful");

        return ResponseEntity.ok(response);
    }


}