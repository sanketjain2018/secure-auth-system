package in.sj.secureauth.repository;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import in.sj.secureauth.entity.PasswordResetToken;

public interface PasswordResetTokenRepository
        extends JpaRepository<PasswordResetToken, Long> {

    Optional<PasswordResetToken> findByTokenHash(String tokenHash);

    void deleteByUserId(Long userId);
}