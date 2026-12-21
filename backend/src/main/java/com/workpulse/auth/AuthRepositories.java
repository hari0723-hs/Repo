package com.workpulse.auth;

import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface AuthRepositories {
    interface TenantRepo extends JpaRepository<Tenant, UUID> {
        Optional<Tenant> findByCodeIgnoreCase(String code);
    }
    interface CompanyRepo extends JpaRepository<Company, UUID> {
        List<Company> findByTenantIdOrderByCreatedAtDesc(UUID tenantId);
        Optional<Company> findByIdAndTenantId(UUID id, UUID tenantId);
    }
    interface UserRepo extends JpaRepository<UserAccount, UUID> {
        List<UserAccount> findByTenantIdOrderByCreatedAtDesc(UUID tenantId);
        Optional<UserAccount> findByTenantIdAndUsernameIgnoreCase(UUID tenantId, String username);
        Optional<UserAccount> findByTenantIdAndEmailIgnoreCase(UUID tenantId, String email);
        Optional<UserAccount> findByIdAndTenantId(UUID id, UUID tenantId);
    }
    interface LoginHistoryRepo extends JpaRepository<LoginHistory, UUID> {
        List<LoginHistory> findTop50ByTenantIdOrderByCreatedAtDesc(UUID tenantId);
    }
}
