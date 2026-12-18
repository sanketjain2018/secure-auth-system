package in.sj.secureauth.service;

import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import in.sj.secureauth.dto.auth.LoginRequest;
import in.sj.secureauth.dto.auth.LoginResponse;
import in.sj.secureauth.dto.auth.RegisterRequest;
import in.sj.secureauth.dto.auth.RegisterResponse;
import in.sj.secureauth.entity.RefreshToken;
import in.sj.secureauth.entity.User;
import in.sj.secureauth.exception.EmailAlreadyExistsException;
import in.sj.secureauth.exception.InvalidCredentialsException;
import in.sj.secureauth.repository.UserRepository;


@Service
public class AuthService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;
    private final RefreshTokenService refreshTokenService;
    private final EmailVerificationService emailVerificationService;

    public AuthService(
            UserRepository userRepository,
            PasswordEncoder passwordEncoder,
            JwtService jwtService,
            RefreshTokenService refreshTokenService,
            EmailVerificationService emailVerificationService) {

        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
        this.jwtService = jwtService;
        this.refreshTokenService = refreshTokenService;
        this.emailVerificationService = emailVerificationService;
    }

    // REGISTER
    @Transactional
    public RegisterResponse register(RegisterRequest request) {

        if (userRepository.existsByEmail(request.getEmail())) {

            throw new EmailAlreadyExistsException(
                    "Email is already registered"
            );
        }

        User user = new User();

        user.setFullName(request.getFullName());
        user.setEmail(request.getEmail());
        user.setPassword(
                passwordEncoder.encode(request.getPassword())
        );
        user.setRole("USER");

        // Account enabled, but email not verified.
        user.setEnabled(true);
        user.setEmailVerified(false);

        User savedUser = userRepository.save(user);

        // Send verification email.
        emailVerificationService.sendVerificationEmail(savedUser);

        RegisterResponse response = new RegisterResponse();

        response.setId(savedUser.getId());
        response.setFullName(savedUser.getFullName());
        response.setEmail(savedUser.getEmail());
        response.setMessage(
                "Registration successful. Please verify your email."
        );

        return response;
    }

    // LOGIN
    @Transactional
    public LoginResponse login(LoginRequest request) {

        User user = userRepository.findByEmail(request.getEmail())
                .orElseThrow(() -> new InvalidCredentialsException(
                        "Invalid email or password"
                ));

        if (!passwordEncoder.matches(
                request.getPassword(),
                user.getPassword())) {

            throw new InvalidCredentialsException(
                    "Invalid email or password"
            );
        }

        if (!user.isEnabled()) {

            throw new ResponseStatusException(
                    HttpStatus.FORBIDDEN,
                    "User account is disabled"
            );
        }

        if (!user.isEmailVerified()) {

            throw new ResponseStatusException(
                    HttpStatus.FORBIDDEN,
                    "Please verify your email before logging in"
            );
        }

        String accessToken =
                jwtService.generateAccessToken(user);

        String refreshToken =
                refreshTokenService.createRefreshToken(user);

        LoginResponse response = new LoginResponse();

        response.setUserId(user.getId());
        response.setFullName(user.getFullName());
        response.setEmail(user.getEmail());
        response.setRole(user.getRole());
        response.setAccessToken(accessToken);
        response.setRefreshToken(refreshToken);
        response.setTokenType("Bearer");
        response.setMessage("Login successful");

        return response;
    }

    // REFRESH TOKEN
    @Transactional
    public LoginResponse refresh(String rawRefreshToken) {

        RefreshToken oldRefreshToken =
                refreshTokenService.validateRefreshToken(rawRefreshToken);

        User user = oldRefreshToken.getUser();

        oldRefreshToken.setRevoked(true);

        String newRefreshToken =
                refreshTokenService.createRefreshToken(user);

        String newAccessToken =
                jwtService.generateAccessToken(user);

        LoginResponse response = new LoginResponse();

        response.setUserId(user.getId());
        response.setFullName(user.getFullName());
        response.setEmail(user.getEmail());
        response.setRole(user.getRole());
        response.setAccessToken(newAccessToken);
        response.setRefreshToken(newRefreshToken);
        response.setTokenType("Bearer");
        response.setMessage("Token refreshed successfully");

        return response;
    }

    // LOGOUT
    @Transactional
    public void logout(String rawRefreshToken) {

        refreshTokenService.revokeRefreshToken(rawRefreshToken);
    }

    // RESEND VERIFICATION EMAIL
    @Transactional(readOnly = true)
    public void resendVerificationEmail(String email) {

        User user = userRepository.findByEmail(email)
                .orElse(null);

        // Generic response avoids revealing whether an account exists.
        if (user != null && !user.isEmailVerified()) {

            emailVerificationService.resendVerificationEmail(user);
        }
    }
}