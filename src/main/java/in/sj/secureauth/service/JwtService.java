package in.sj.secureauth.service;

import java.time.Instant;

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

    private static final String JWT_ISSUER = "secure-auth-system";

    private final JwtEncoder jwtEncoder;
    private final long expirationTime;

    public JwtService(
            JwtEncoder jwtEncoder,
            @Value("${jwt.access-token-expiration}") long expirationTime) {

        this.jwtEncoder = jwtEncoder;
        this.expirationTime = expirationTime;
    }

    public String generateAccessToken(User user) {

        Instant now = Instant.now();

        Instant expiration = now.plusMillis(expirationTime);

        JwtClaimsSet claims = JwtClaimsSet.builder()
                .issuer(JWT_ISSUER)
                .subject(user.getEmail())
                .issuedAt(now)
                .expiresAt(expiration)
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
}