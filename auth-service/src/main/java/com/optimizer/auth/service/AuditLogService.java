package com.optimizer.auth.service;

import com.optimizer.auth.entity.AuditLog;
import com.optimizer.auth.repository.AuditLogRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.List;

@Service
public class AuditLogService {

    private final AuditLogRepository auditLogRepository;

    public AuditLogService(AuditLogRepository auditLogRepository) {
        this.auditLogRepository = auditLogRepository;
    }

    @Transactional
    public void log(Long userId, String username, String action, String ipAddress) {
        AuditLog auditLog = new AuditLog(userId, username, action, ipAddress, Instant.now());
        auditLogRepository.save(auditLog);
    }

    public List<AuditLog> getLogsByUsername(String username) {
        return auditLogRepository.findByUsername(username);
    }

    public List<AuditLog> getAllLogs() {
        return auditLogRepository.findAll();
    }
}
