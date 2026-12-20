package in.sj.secureauth.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import in.sj.secureauth.entity.AuditLog;

public interface AuditLogRepository
        extends JpaRepository<AuditLog, Long> {

    // Find audit records for a particular user
    List<AuditLog> findByUserIdOrderByCreatedAtDesc(Long userId);

    // Find audit records by event type
    List<AuditLog> findByEventTypeOrderByCreatedAtDesc(String eventType);

    // Find audit records by email
    List<AuditLog> findByEmailOrderByCreatedAtDesc(String email);
}