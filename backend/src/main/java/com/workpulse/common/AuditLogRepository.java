package com.workpulse.common;

import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface AuditLogRepository extends JpaRepository<AuditLog, UUID> {
    List<AuditLog> findTop100ByTenantIdOrderByCreatedAtDesc(UUID tenantId);
    Optional<AuditLog> findTop1ByTenantIdOrderByCreatedAtDesc(UUID tenantId);
}
