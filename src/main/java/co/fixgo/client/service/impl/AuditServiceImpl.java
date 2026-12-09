package co.fixgo.client.service.impl;

import co.fixgo.client.model.AuditLog;
import co.fixgo.client.repository.AuditLogRepository;
import co.fixgo.client.service.AuditService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

@Service
public class AuditServiceImpl implements AuditService {

    static final String MODULE = "client";

    private final AuditLogRepository auditLog;

    public AuditServiceImpl(AuditLogRepository auditLog) {
        this.auditLog = auditLog;
    }

    @Override
    @Transactional
    public void success(Long userId, String action) {
        // ip stays null: internal calls come from another service, not from the user's device.
        auditLog.save(new AuditLog(userId, action, MODULE, AuditLog.SUCCESS, null));
    }

    @Override
    @Transactional(propagation = Propagation.REQUIRES_NEW)
    public void failure(Long userId, String action) {
        auditLog.save(new AuditLog(userId, action, MODULE, AuditLog.FAILURE, null));
    }
}
