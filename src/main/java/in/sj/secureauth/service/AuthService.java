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
    private final LoginAttemptService loginAttemptService;
    private final AuditLogService auditLogService;

    public AuthService(
            UserRepository userRepository,
            PasswordEncoder passwordEncoder,
            JwtService jwtService,
            RefreshTokenService refreshTokenService,
            EmailVerificationService emailVerificationService,
            LoginAttemptService loginAttemptService,
            AuditLogService auditLogService) {

        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
        this.jwtService = jwtService;
        this.refreshTokenService = refreshTokenService;
        this.emailVerificationService = emailVerificationService;
        this.loginAttemptService = loginAttemptService;
        this.auditLogService = auditLogService;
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

        user.setEnabled(true);
        user.setEmailVerified(false);

        User savedUser = userRepository.save(user);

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

    // LOGIN WITH ACCOUNT LOCKOUT AND AUDIT LOGGING
    @Transactional
    public LoginResponse login(LoginRequest request) {

        User user = userRepository.findByEmail(request.getEmail())
                .orElse(null);

        // Unknown email
        if (user == null) {

            auditLogService.logEvent(
                    null,
                    request.getEmail(),
                    "LOGIN_FAILED",
                    "Login attempted with an unknown email address"
            );

            throw new InvalidCredentialsException(
                    "Invalid email or password"
            );
        }

        // Check whether account is locked
        if (loginAttemptService.isAccountLocked(user)) {

            long remainingMinutes =
                    loginAttemptService.getRemainingLockMinutes(user);

            auditLogService.logEvent(
                    user.getId(),
                    user.getEmail(),
                    "LOGIN_BLOCKED",
                    "Login attempted while account was locked"
            );

            throw new ResponseStatusException(
                    HttpStatus.LOCKED,
                    "Account temporarily locked. Try again after "
                            + remainingMinutes + " minutes."
            );
        }

        // Check password
        if (!passwordEncoder.matches(
                request.getPassword(),
                user.getPassword())) {

            int attempts = loginAttemptService
                    .recordFailedAttempt(user.getId());

            auditLogService.logEvent(
                    user.getId(),
                    user.getEmail(),
                    "LOGIN_FAILED",
                    "Incorrect password. Failed attempts: "
                            + attempts + "/5"
            );

            if (attempts >= 5) {

                auditLogService.logEvent(
                        user.getId(),
                        user.getEmail(),
                        "ACCOUNT_LOCKED",
                        "Account locked after five failed login attempts"
                );

                throw new ResponseStatusException(
                        HttpStatus.LOCKED,
                        "Too many failed login attempts. "
                                + "Account locked for 15 minutes."
                );
            }

            throw new InvalidCredentialsException(
                    "Invalid email or password. Failed attempts: "
                            + attempts + "/5"
            );
        }

        // Check account status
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

        // Successful login: reset failed attempts
        loginAttemptService.resetFailedAttempts(user.getId());

        String accessToken =
                jwtService.generateAccessToken(user);

        String refreshToken =
                refreshTokenService.createRefreshToken(user);

        // Record successful login
        auditLogService.logEvent(
                user.getId(),
                user.getEmail(),
                "LOGIN_SUCCESS",
                "User logged in successfully"
        );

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

        RefreshToken refreshToken =
                refreshTokenService.validateRefreshToken(rawRefreshToken);

        User user = refreshToken.getUser();

        refreshTokenService.revokeRefreshToken(rawRefreshToken);

        auditLogService.logEvent(
                user.getId(),
                user.getEmail(),
                "LOGOUT",
                "User logged out successfully"
        );
    }

    // RESEND VERIFICATION EMAIL
    @Transactional
    public void resendVerificationEmail(String email) {

        User user = userRepository.findByEmail(email)
                .orElse(null);

        if (user != null && !user.isEmailVerified()) {

            emailVerificationService.resendVerificationEmail(user);
        }
    }
}