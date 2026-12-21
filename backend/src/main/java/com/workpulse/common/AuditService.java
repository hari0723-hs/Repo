package com.workpulse.common;

import org.slf4j.MDC;
import org.springframework.stereotype.Service;
import java.time.Instant;
import java.util.UUID;

@Service
public class AuditService {
    private final AuditLogRepository repo;

    public AuditService(AuditLogRepository repo) {
        this.repo = repo;
    }

    public AuditLog record(UUID tenantId, String module, String action, String targetType, String targetId, String reason, String maskedChangesJson) {
        AuthenticatedUser actor = TenantContext.get();
        String prevHash = repo.findTop1ByTenantIdOrderByCreatedAtDesc(tenantId)
                .map(AuditLog::getEntryHash)
                .orElse("GENESIS");
        AuditLog log = new AuditLog();
        log.setTenantId(tenantId);
        log.setCompanyId(actor != null ? actor.companyId() : null);
        log.setActorUserId(actor != null ? actor.userId() : null);
        log.setActorName(actor != null ? actor.fullName() : "SYSTEM");
        log.setActorRole(actor != null ? actor.roleCode() : "SYSTEM");
        log.setRequestId(MDC.get("requestId"));
        log.setModule(module);
        log.setAction(action);
        log.setTargetType(targetType);
        log.setTargetId(targetId);
        log.setReason(reason);
        log.setChangesMaskedJson(maskedChangesJson);
        log.setPrevHash(prevHash);
        log.setCreatedAt(Instant.now());
        String payload = String.join("|", prevHash, tenantId.toString(), module, action,
                String.valueOf(targetType), String.valueOf(targetId),
                String.valueOf(log.getActorUserId()), log.getCreatedAt().toString(),
                String.valueOf(maskedChangesJson));
        log.setEntryHash(MaskingUtils.sha256(payload));
        return repo.save(log);
    }
}
