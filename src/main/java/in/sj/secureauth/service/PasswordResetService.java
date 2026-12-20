package in.sj.secureauth.service;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.SecureRandom;
import java.time.LocalDateTime;
import java.util.Base64;
import java.util.HexFormat;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import in.sj.secureauth.entity.PasswordResetToken;
import in.sj.secureauth.entity.User;
import in.sj.secureauth.repository.PasswordResetTokenRepository;
import in.sj.secureauth.repository.UserRepository;

@Service
public class PasswordResetService {

    private final PasswordResetTokenRepository tokenRepository;
    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final EmailService emailService;
    private final RefreshTokenService refreshTokenService;
    private final AuditLogService auditLogService;

    private final long expirationTime;

    private final SecureRandom secureRandom = new SecureRandom();

    public PasswordResetService(
            PasswordResetTokenRepository tokenRepository,
            UserRepository userRepository,
            PasswordEncoder passwordEncoder,
            EmailService emailService,
            RefreshTokenService refreshTokenService,
            AuditLogService auditLogService,
            @Value("${app.password-reset.expiration}") long expirationTime) {

        this.tokenRepository = tokenRepository;
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
        this.emailService = emailService;
        this.refreshTokenService = refreshTokenService;
        this.auditLogService = auditLogService;
        this.expirationTime = expirationTime;
    }

    // Generate password reset token and send email
    @Transactional
    public void forgotPassword(String email) {

        User user = userRepository.findByEmail(email)
                .orElse(null);

        // Do not reveal whether an email exists
        if (user == null || !user.isEnabled() || !user.isEmailVerified()) {
            return;
        }

        // Remove previous reset tokens
        tokenRepository.deleteByUserId(user.getId());

        // Generate secure random token
        byte[] randomBytes = new byte[32];
        secureRandom.nextBytes(randomBytes);

        String rawToken = Base64.getUrlEncoder()
                .withoutPadding()
                .encodeToString(randomBytes);

        // Hash token before storing
        String tokenHash = hashToken(rawToken);

        PasswordResetToken resetToken = new PasswordResetToken();

        resetToken.setUser(user);
        resetToken.setTokenHash(tokenHash);
        resetToken.setExpiresAt(
                LocalDateTime.now().plusNanos(expirationTime * 1_000_000)
        );
        resetToken.setUsed(false);

        tokenRepository.save(resetToken);

        // Create reset link
        String resetLink = "http://localhost:5173/reset-password?token="
                + rawToken;

        // Send email using Brevo
        emailService.sendPasswordResetEmail(
                user.getEmail(),
                resetLink
        );
    }

    // Validate token and update password
    @Transactional
    public void resetPassword(String rawToken, String newPassword) {

        if (rawToken == null || rawToken.isBlank()) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Password reset token is required"
            );
        }

        String tokenHash = hashToken(rawToken);

        PasswordResetToken resetToken = tokenRepository
                .findByTokenHash(tokenHash)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.BAD_REQUEST,
                        "Invalid password reset token"
                ));

        if (resetToken.isUsed()) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Password reset token has already been used"
            );
        }

        if (resetToken.getExpiresAt().isBefore(LocalDateTime.now())) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Password reset token has expired"
            );
        }

        User user = resetToken.getUser();

        // Update password using BCrypt
        user.setPassword(passwordEncoder.encode(newPassword));

        userRepository.save(user);

        // Mark password reset token as used
        resetToken.setUsed(true);

        tokenRepository.save(resetToken);

        // Revoke all active refresh tokens for this user
        int revokedTokens = refreshTokenService
                .revokeAllRefreshTokens(user.getId());

        // Record successful password reset
        auditLogService.logEvent(
                user.getId(),
                user.getEmail(),
                "PASSWORD_RESET",
                "User successfully reset their password"
        );

        System.out.println(
                "Password reset successful. Refresh tokens revoked: "
                        + revokedTokens
        );
    }

    // SHA-256 token hashing
    private String hashToken(String token) {

        try {

            MessageDigest digest = MessageDigest.getInstance("SHA-256");

            byte[] hash = digest.digest(
                    token.getBytes(StandardCharsets.UTF_8)
            );

            return HexFormat.of().formatHex(hash);

        } catch (Exception exception) {

            throw new IllegalStateException(
                    "Unable to hash password reset token",
                    exception
            );
        }
    }
}