package in.sj.secureauth.config;

import java.util.Base64;

import javax.crypto.SecretKey;
import javax.crypto.spec.SecretKeySpec;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.oauth2.jose.jws.MacAlgorithm;
import org.springframework.security.oauth2.jwt.JwtDecoder;
import org.springframework.security.oauth2.jwt.JwtEncoder;
import org.springframework.security.oauth2.jwt.NimbusJwtDecoder;
import org.springframework.security.oauth2.jwt.NimbusJwtEncoder;

import com.nimbusds.jose.jwk.source.ImmutableSecret;

import org.springframework.security.oauth2.core.OAuth2Error;
import org.springframework.security.oauth2.core.OAuth2TokenValidator;
import org.springframework.security.oauth2.core.OAuth2TokenValidatorResult;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.jwt.JwtValidators;
import org.springframework.security.oauth2.core.DelegatingOAuth2TokenValidator;


@Configuration
public class JwtConfig {

    @Value("${jwt.secret}")
    private String jwtSecret;

    // Create secret key
    @Bean
    public SecretKey secretKey() {

        byte[] decodedKey = Base64.getDecoder().decode(jwtSecret);

        if (decodedKey.length < 32) {
            throw new IllegalArgumentException(
                    "JWT secret must contain at least 32 bytes"
            );
        }

        return new SecretKeySpec(decodedKey, "HmacSHA256");
    }

    // Configure JWT Encoder
    @Bean
    public JwtEncoder jwtEncoder(SecretKey secretKey) {

        return new NimbusJwtEncoder(
                new ImmutableSecret<>(secretKey)
        );
    }

    private OAuth2TokenValidator<Jwt> jwtClaimsValidator() {

        return jwt -> {

            Object userId = jwt.getClaims().get("userId");
            String email = jwt.getClaimAsString("email");
            String role = jwt.getClaimAsString("role");
            String subject = jwt.getSubject();

            if (!(userId instanceof Number)
                    || ((Number) userId).longValue() <= 0) {

                return OAuth2TokenValidatorResult.failure(
                        new OAuth2Error(
                                "invalid_token",
                                "Invalid or missing userId claim",
                                null
                        )
                );
            }

            if (email == null || email.isBlank()) {

                return OAuth2TokenValidatorResult.failure(
                        new OAuth2Error(
                                "invalid_token",
                                "Missing email claim",
                                null
                        )
                );
            }

            if (role == null
                    || (!role.equals("USER") && !role.equals("ADMIN"))) {

                return OAuth2TokenValidatorResult.failure(
                        new OAuth2Error(
                                "invalid_token",
                                "Invalid role claim",
                                null
                        )
                );
            }

            if (subject == null || !subject.equals(email)) {

                return OAuth2TokenValidatorResult.failure(
                        new OAuth2Error(
                                "invalid_token",
                                "JWT subject and email do not match",
                                null
                        )
                );
            }

            return OAuth2TokenValidatorResult.success();
        };
    }


    @Bean
    public JwtDecoder jwtDecoder(SecretKey secretKey) {

        NimbusJwtDecoder decoder = NimbusJwtDecoder
                .withSecretKey(secretKey)
                .macAlgorithm(MacAlgorithm.HS256)
                .build();

        OAuth2TokenValidator<Jwt> validator =
                new DelegatingOAuth2TokenValidator<>(
                        JwtValidators.createDefaultWithIssuer(
                                "secure-auth-system"
                        ),
                        jwtClaimsValidator()
                );

        decoder.setJwtValidator(validator);

        return decoder;
    }
}
