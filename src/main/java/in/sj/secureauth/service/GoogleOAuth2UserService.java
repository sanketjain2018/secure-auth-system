package in.sj.secureauth.service;

import java.util.UUID;

import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.oauth2.client.userinfo.DefaultOAuth2UserService;
import org.springframework.security.oauth2.client.userinfo.OAuth2UserRequest;
import org.springframework.security.oauth2.client.userinfo.OAuth2UserService;
import org.springframework.security.oauth2.core.OAuth2AuthenticationException;
import org.springframework.security.oauth2.core.user.OAuth2User;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import in.sj.secureauth.entity.User;
import in.sj.secureauth.repository.UserRepository;

@Service
public class GoogleOAuth2UserService
        implements OAuth2UserService<OAuth2UserRequest, OAuth2User> {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    private final DefaultOAuth2UserService defaultOAuth2UserService =
            new DefaultOAuth2UserService();

    public GoogleOAuth2UserService(
            UserRepository userRepository,
            PasswordEncoder passwordEncoder) {

        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    @Transactional
    public OAuth2User loadUser(OAuth2UserRequest userRequest)
            throws OAuth2AuthenticationException {

        OAuth2User googleUser =
                defaultOAuth2UserService.loadUser(userRequest);

        String email = googleUser.getAttribute("email");

        String name = googleUser.getAttribute("name");

        Boolean emailVerified =
                googleUser.getAttribute("email_verified");

        if (email == null || email.isBlank()) {
            throw new OAuth2AuthenticationException(
                    "Google account email is missing"
            );
        }

        if (!Boolean.TRUE.equals(emailVerified)) {
            throw new OAuth2AuthenticationException(
                    "Google email address is not verified"
            );
        }

        User user = userRepository.findByEmail(email)
                .orElseGet(() -> createGoogleUser(email, name));

        // Google has verified ownership of this email.
        if (!user.isEmailVerified()) {
            user.setEmailVerified(true);
            userRepository.save(user);
        }

        if (!user.isEnabled()) {
            throw new OAuth2AuthenticationException(
                    "User account is disabled"
            );
        }

        return googleUser;
    }

    private User createGoogleUser(String email, String name) {

        User user = new User();

        user.setFullName(
                name != null && !name.isBlank()
                        ? name
                        : email.substring(0, email.indexOf("@"))
        );

        user.setEmail(email);

        // Google users don't need a local password.
        // Store a random BCrypt hash to satisfy the database constraint.
        String randomPassword = UUID.randomUUID().toString();

        user.setPassword(passwordEncoder.encode(randomPassword));

        user.setRole("USER");
        user.setEnabled(true);
        user.setEmailVerified(true);

        return userRepository.save(user);
    }
}