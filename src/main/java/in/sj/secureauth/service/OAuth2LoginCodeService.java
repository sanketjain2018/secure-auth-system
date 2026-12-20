package in.sj.secureauth.service;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.security.SecureRandom;
import java.time.LocalDateTime;
import java.util.Base64;
import java.util.HexFormat;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import in.sj.secureauth.entity.OAuth2LoginCode;
import in.sj.secureauth.entity.User;
import in.sj.secureauth.repository.OAuth2LoginCodeRepository;

@Service
public class OAuth2LoginCodeService {

    private static final long CODE_EXPIRATION_MINUTES = 2;

    private final OAuth2LoginCodeRepository repository;

    private final SecureRandom secureRandom = new SecureRandom();

    public OAuth2LoginCodeService(
            OAuth2LoginCodeRepository repository) {

        this.repository = repository;
    }

    // Generate a temporary OAuth2 login code.
    @Transactional
    public String generateCode(User user) {

        // Remove expired codes.
        repository.deleteByExpiresAtBefore(LocalDateTime.now());

        byte[] randomBytes = new byte[32];

        secureRandom.nextBytes(randomBytes);

        String rawCode = Base64.getUrlEncoder()
                .withoutPadding()
                .encodeToString(randomBytes);

        OAuth2LoginCode loginCode = new OAuth2LoginCode();

        loginCode.setCodeHash(hashCode(rawCode));
        loginCode.setUser(user);

        loginCode.setExpiresAt(
                LocalDateTime.now()
                        .plusMinutes(CODE_EXPIRATION_MINUTES)
        );

        loginCode.setUsed(false);

        repository.save(loginCode);

        return rawCode;
    }

    // Validate and consume the temporary code.
    @Transactional
    public User consumeCode(String rawCode) {

        if (rawCode == null || rawCode.isBlank()) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "OAuth2 login code is required"
            );
        }

        String codeHash = hashCode(rawCode);

        OAuth2LoginCode loginCode = repository
                .findByCodeHash(codeHash)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.UNAUTHORIZED,
                        "Invalid OAuth2 login code"
                ));

        if (loginCode.isUsed()) {
            throw new ResponseStatusException(
                    HttpStatus.UNAUTHORIZED,
                    "OAuth2 login code has already been used"
            );
        }

        if (!loginCode.getExpiresAt().isAfter(LocalDateTime.now())) {
            throw new ResponseStatusException(
                    HttpStatus.UNAUTHORIZED,
                    "OAuth2 login code has expired"
            );
        }

        // Mark the code as used.
        loginCode.setUsed(true);

        repository.save(loginCode);

        return loginCode.getUser();
    }

    // Generate SHA-256 hash.
    private String hashCode(String rawCode) {

        try {

            MessageDigest digest =
                    MessageDigest.getInstance("SHA-256");

            byte[] hashBytes = digest.digest(
                    rawCode.getBytes(StandardCharsets.UTF_8)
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