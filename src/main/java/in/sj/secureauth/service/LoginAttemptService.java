package in.sj.secureauth.service;

import java.time.LocalDateTime;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import in.sj.secureauth.entity.User;
import in.sj.secureauth.repository.UserRepository;

@Service
public class LoginAttemptService {

    private static final int MAX_FAILED_ATTEMPTS = 5;
    private static final long LOCK_DURATION_MINUTES = 15;

    private final UserRepository userRepository;

    public LoginAttemptService(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    // Record failed login attempt
    @Transactional(propagation = Propagation.REQUIRES_NEW)
    public int recordFailedAttempt(Long userId) {

        User user = userRepository.findById(userId)
                .orElseThrow(() ->
                        new IllegalStateException("User not found"));

        LocalDateTime now = LocalDateTime.now();

        // Reset expired lock
        if (user.getAccountLockedUntil() != null
                && !user.getAccountLockedUntil().isAfter(now)) {

            user.setAccountLockedUntil(null);
            user.setFailedLoginAttempts(0);
        }

        int attempts = user.getFailedLoginAttempts() + 1;

        user.setFailedLoginAttempts(attempts);

        // Lock account after maximum failed attempts
        if (attempts >= MAX_FAILED_ATTEMPTS) {

            user.setAccountLockedUntil(
                    now.plusMinutes(LOCK_DURATION_MINUTES)
            );
        }

        userRepository.save(user);

        return attempts;
    }

    // Reset failed attempts after successful login
    @Transactional(propagation = Propagation.REQUIRES_NEW)
    public void resetFailedAttempts(Long userId) {

        User user = userRepository.findById(userId)
                .orElseThrow(() ->
                        new IllegalStateException("User not found"));

        user.setFailedLoginAttempts(0);
        user.setAccountLockedUntil(null);
        user.setLastLoginAt(LocalDateTime.now());

        userRepository.save(user);
    }

    // Check whether account is currently locked
    @Transactional(readOnly = true)
    public boolean isAccountLocked(User user) {

        LocalDateTime lockedUntil = user.getAccountLockedUntil();

        return lockedUntil != null
                && lockedUntil.isAfter(LocalDateTime.now());
    }

    // Return remaining lock time
    public long getRemainingLockMinutes(User user) {

        if (user.getAccountLockedUntil() == null) {
            return 0;
        }

        long seconds = java.time.Duration.between(
                LocalDateTime.now(),
                user.getAccountLockedUntil()
        ).getSeconds();

        if (seconds <= 0) {
            return 0;
        }

        return (seconds + 59) / 60;
    }
}