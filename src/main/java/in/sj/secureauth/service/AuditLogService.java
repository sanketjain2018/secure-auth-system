package in.sj.secureauth.service;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.context.request.RequestAttributes;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

import in.sj.secureauth.entity.AuditLog;
import in.sj.secureauth.repository.AuditLogRepository;

import jakarta.servlet.http.HttpServletRequest;

@Service
public class AuditLogService {

    private final AuditLogRepository auditLogRepository;

    public AuditLogService(AuditLogRepository auditLogRepository) {
        this.auditLogRepository = auditLogRepository;
    }

    // Save a security audit event
    @Transactional(propagation = Propagation.REQUIRES_NEW)
    public void logEvent(
            Long userId,
            String email,
            String eventType,
            String description) {

        try {

            AuditLog auditLog = new AuditLog();

            auditLog.setUserId(userId);
            auditLog.setEmail(email);
            auditLog.setEventType(eventType);
            auditLog.setDescription(description);
            auditLog.setIpAddress(getClientIpAddress());

            auditLogRepository.save(auditLog);

        } catch (Exception exception) {

            System.err.println(
                    "Failed to save audit log: " + exception.getMessage()
            );
        }
    }

    // Get client IP address from the current HTTP request
    private String getClientIpAddress() {

        RequestAttributes attributes =
                RequestContextHolder.getRequestAttributes();

        if (attributes instanceof ServletRequestAttributes servletAttributes) {

            HttpServletRequest request = servletAttributes.getRequest();

            return request.getRemoteAddr();
        }

        return "UNKNOWN";
    }
}