package com.workpulse.common;

import java.util.Set;
import java.util.UUID;

public record AuthenticatedUser(
        UUID userId,
        UUID tenantId,
        UUID companyId,
        String username,
        String email,
        String fullName,
        String roleCode,
        UUID employeeId,
        UUID clientId,
        UUID vendorId,
        Set<String> permissions
) {
    public boolean hasPermission(String permission) {
        return "PLATFORM_ADMIN".equals(roleCode)
                || "COMPANY_OWNER".equals(roleCode)
                || permissions.contains("*")
                || permissions.contains(permission);
    }
}
