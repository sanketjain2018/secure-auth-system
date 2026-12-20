package in.sj.secureauth.repository;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import in.sj.secureauth.entity.OAuth2LoginCode;

public interface OAuth2LoginCodeRepository
        extends JpaRepository<OAuth2LoginCode, Long> {

    Optional<OAuth2LoginCode> findByCodeHash(String codeHash);

    void deleteByExpiresAtBefore(
            java.time.LocalDateTime dateTime
    );
}