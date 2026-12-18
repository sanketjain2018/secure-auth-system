package in.sj.secureauth.service;

import java.time.Instant;
import java.util.Base64;

import javax.crypto.SecretKey;
import javax.crypto.spec.SecretKeySpec;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.oauth2.jose.jws.MacAlgorithm;
import org.springframework.security.oauth2.jwt.JwsHeader;
import org.springframework.security.oauth2.jwt.JwtClaimsSet;
import org.springframework.security.oauth2.jwt.JwtEncoder;
import org.springframework.security.oauth2.jwt.JwtEncoderParameters;
import org.springframework.stereotype.Service;

import in.sj.secureauth.entity.User;

@Service
public class JwtService {

    private final JwtEncoder jwtEncoder;
    private final SecretKey secretKey;
    private final long expirationTime;

    public JwtService(
            JwtEncoder jwtEncoder,
            @Value("${jwt.secret}") String secret,
            @Value("${jwt.access-token-expiration}") long expirationTime) {

        byte[] decodedKey = Base64.getDecoder().decode(secret);

        this.secretKey = new SecretKeySpec(
                decodedKey,
                "HmacSHA256"
        );

        this.jwtEncoder = jwtEncoder;
        this.expirationTime = expirationTime;
    }

    public String generateAccessToken(User user) {

        Instant now = Instant.now();

        JwtClaimsSet claims = JwtClaimsSet.builder()
                .issuer("secure-auth-system")
                .subject(user.getEmail())
                .issuedAt(now)
                .expiresAt(now.plusMillis(expirationTime))
                .claim("userId", user.getId())
                .claim("email", user.getEmail())
                .claim("role", user.getRole())
                .build();

        JwsHeader header = JwsHeader
                .with(MacAlgorithm.HS256)
                .build();

        return jwtEncoder.encode(
                JwtEncoderParameters.from(header, claims)
        ).getTokenValue();
    }

    public SecretKey getSecretKey() {
        return secretKey;
    }
}