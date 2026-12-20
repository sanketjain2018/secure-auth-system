package in.sj.secureauth.service;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.security.SecureRandom;
import java.time.LocalDateTime;
import java.util.Base64;
import java.util.HexFormat;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import in.sj.secureauth.entity.EmailVerificationToken;
import in.sj.secureauth.entity.User;
import in.sj.secureauth.repository.EmailVerificationTokenRepository;

@Service
public class EmailVerificationService {

    private final EmailVerificationTokenRepository tokenRepository;
    private final EmailService emailService;
    private final AuditLogService auditLogService;

    private final long expirationTime;
    private final String frontendUrl;

    private final SecureRandom secureRandom = new SecureRandom();

    public EmailVerificationService(
            EmailVerificationTokenRepository tokenRepository,
            EmailService emailService,
            AuditLogService auditLogService,
            @Value("${app.email.verification-expiration}") long expirationTime,
            @Value("${app.frontend.url}") String frontendUrl) {

        this.tokenRepository = tokenRepository;
        this.emailService = emailService;
        this.auditLogService = auditLogService;
        this.expirationTime = expirationTime;
        this.frontendUrl = frontendUrl;
    }

    // Generate and send verification email.
    @Transactional
    public void sendVerificationEmail(User user) {

        tokenRepository.deleteByUserId(user.getId());

        byte[] randomBytes = new byte[32];
        secureRandom.nextBytes(randomBytes);

        String rawToken = Base64.getUrlEncoder()
                .withoutPadding()
                .encodeToString(randomBytes);

        String tokenHash = hashToken(rawToken);

        EmailVerificationToken verificationToken =
                new EmailVerificationToken();

        verificationToken.setUser(user);
        verificationToken.setTokenHash(tokenHash);

        verificationToken.setExpiresAt(
                LocalDateTime.now().plusNanos(
                        expirationTime * 1_000_000
                )
        );

        verificationToken.setUsed(false);

        tokenRepository.save(verificationToken);

        String verificationLink =
                frontendUrl + "/verify-email?token=" + rawToken;

        emailService.sendVerificationEmail(
                user.getEmail(),
                verificationLink
        );
    }

    // Verify email using the original token.
    @Transactional
    public void verifyEmail(String rawToken) {

        if (rawToken == null || rawToken.isBlank()) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Verification token is required"
            );
        }

        String tokenHash = hashToken(rawToken);

        EmailVerificationToken verificationToken =
                tokenRepository.findByTokenHash(tokenHash)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.BAD_REQUEST,
                        "Invalid verification token"
                ));

        if (verificationToken.isUsed()) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Verification token has already been used"
            );
        }

        if (!verificationToken.getExpiresAt()
                .isAfter(LocalDateTime.now())) {

            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Verification token has expired"
            );
        }

        User user = verificationToken.getUser();

        user.setEmailVerified(true);

        verificationToken.setUsed(true);

        // Audit logging
        auditLogService.logEvent(
                user.getId(),
                user.getEmail(),
                "EMAIL_VERIFIED",
                "User successfully verified their email address"
        );
    }

    // Generate a new verification email.
    @Transactional
    public void resendVerificationEmail(User user) {

        if (user.isEmailVerified()) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Email is already verified"
            );
        }

        sendVerificationEmail(user);

        // Audit logging
        auditLogService.logEvent(
                user.getId(),
                user.getEmail(),
                "VERIFICATION_EMAIL_RESENT",
                "Email verification link was resent"
        );
    }

    // SHA-256 hashing.
    public String hashToken(String rawToken) {

        try {

            MessageDigest digest =
                    MessageDigest.getInstance("SHA-256");

            byte[] hashBytes = digest.digest(
                    rawToken.getBytes(StandardCharsets.UTF_8)
            );

            return HexFormat.of().formatHex(hashBytes);

        } catch (NoSuchAlgorithmException exception) {

            throw new IllegalStateException(
                    "SHA-256 algorithm is not available",
                    exception
            );
        }
    }
}