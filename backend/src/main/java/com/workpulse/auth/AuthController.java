package com.workpulse.auth;

import com.workpulse.common.*;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;

import java.time.Instant;
import java.util.*;

@RestController
@RequestMapping("/api/v1")
public class AuthController {

    private final AuthRepositories.TenantRepo tenantRepo;
    private final AuthRepositories.CompanyRepo companyRepo;
    private final AuthRepositories.UserRepo userRepo;
    private final AuthRepositories.LoginHistoryRepo loginHistoryRepo;
    private final AuditLogRepository auditLogRepo;
    private final AuditService auditService;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;

    public AuthController(
            AuthRepositories.TenantRepo tenantRepo,
            AuthRepositories.CompanyRepo companyRepo,
            AuthRepositories.UserRepo userRepo,
            AuthRepositories.LoginHistoryRepo loginHistoryRepo,
            AuditLogRepository auditLogRepo,
            AuditService auditService,
            PasswordEncoder passwordEncoder,
            JwtService jwtService) {
        this.tenantRepo = tenantRepo;
        this.companyRepo = companyRepo;
        this.userRepo = userRepo;
        this.loginHistoryRepo = loginHistoryRepo;
        this.auditLogRepo = auditLogRepo;
        this.auditService = auditService;
        this.passwordEncoder = passwordEncoder;
        this.jwtService = jwtService;
    }

    @GetMapping("/health")
    public Map<String, Object> health() {
        return Map.of(
                "status", "UP",
                "product", "WorkPulse",
                "version", "1.0.0",
                "timestamp", Instant.now().toString()
        );
    }

    public record RegisterTenantReq(
            @NotBlank @Size(min = 2, max = 32) String companyCode,
            @NotBlank String companyName,
            @NotBlank String adminName,
            @NotBlank @Email String adminEmail,
            @NotBlank @Size(min = 8, max = 100) String password
    ) {}

    public record LoginReq(
            @NotBlank String companyCode,
            @NotBlank String username,
            @NotBlank String password
    ) {}

    public record CreateUserReq(
            @NotBlank String username,
            @NotBlank @Email String email,
            @NotBlank String fullName,
            @NotBlank String roleCode,
            @NotBlank @Size(min = 8) String password,
            UUID employeeId,
            UUID clientId,
            UUID vendorId
    ) {}

    @PostMapping("/auth/register-tenant")
    @Transactional
    public Map<String, Object> registerTenant(@Valid @RequestBody RegisterTenantReq req) {
        String code = req.companyCode().trim().toUpperCase();
        if (tenantRepo.findByCodeIgnoreCase(code).isPresent()) {
            throw ApiException.conflict("TENANT_EXISTS", "Company code already registered");
        }
        Tenant tenant = new Tenant();
        tenant.setCode(code);
        tenant.setName(req.companyName().trim());
        tenant = tenantRepo.save(tenant);

        Company company = new Company();
        company.setTenantId(tenant.getId());
        company.setCode(code);
        company.setLegalName(req.companyName().trim());
        company.setTradeName(req.companyName().trim());
        company.setShortName(code);
        company.setEmail(req.adminEmail().trim().toLowerCase());
        company = companyRepo.save(company);

        UserAccount user = new UserAccount();
        user.setTenantId(tenant.getId());
        user.setCompanyId(company.getId());
        user.setUsername(req.adminEmail().trim().toLowerCase());
        user.setEmail(req.adminEmail().trim().toLowerCase());
        user.setFullName(req.adminName().trim());
        user.setRoleCode("COMPANY_OWNER");
        user.setPasswordHash(passwordEncoder.encode(req.password()));
        user = userRepo.save(user);

        auditService.record(tenant.getId(), "AUTH", "REGISTER_TENANT", "TENANT", tenant.getId().toString(),
                "New tenant onboarded", "{\"companyCode\":\"" + code + "\"}");

        AuthenticatedUser principal = toPrincipal(user);
        String token = jwtService.generateToken(principal);
        return Map.of(
                "accessToken", token,
                "tokenType", "Bearer",
                "expiresInMinutes", jwtService.getExpirationMinutes(),
                "tenant", tenant,
                "company", company,
                "user", user
        );
    }

    @PostMapping("/auth/login")
    @Transactional
    public Map<String, Object> login(@Valid @RequestBody LoginReq req, HttpServletRequest http) {
        String code = req.companyCode().trim().toUpperCase();
        Tenant tenant = tenantRepo.findByCodeIgnoreCase(code)
                .orElseThrow(() -> ApiException.unauthorized("Invalid company code or credentials"));

        String identifier = req.username().trim().toLowerCase();
        Optional<UserAccount> userOpt = userRepo.findByTenantIdAndEmailIgnoreCase(tenant.getId(), identifier)
                .or(() -> userRepo.findByTenantIdAndUsernameIgnoreCase(tenant.getId(), identifier));

        LoginHistory lh = new LoginHistory();
        lh.setTenantId(tenant.getId());
        lh.setCompanyCode(code);
        lh.setUsername(identifier);
        lh.setIpAddress(http.getRemoteAddr());

        if (userOpt.isEmpty() || !passwordEncoder.matches(req.password(), userOpt.get().getPasswordHash())) {
            lh.setOutcome("FAILED");
            lh.setReason("Invalid credentials");
            loginHistoryRepo.save(lh);
            throw ApiException.unauthorized("Invalid company code or credentials");
        }

        UserAccount user = userOpt.get();
        if (!"ACTIVE".equalsIgnoreCase(user.getStatus())) {
            lh.setUserId(user.getId());
            lh.setOutcome("BLOCKED");
            lh.setReason("Account inactive");
            loginHistoryRepo.save(lh);
            throw ApiException.forbidden("User account is not active");
        }

        user.setFailedAttempts(0);
        user.setLastLoginAt(Instant.now());
        userRepo.save(user);

        lh.setUserId(user.getId());
        lh.setOutcome("SUCCESS");
        loginHistoryRepo.save(lh);

        AuthenticatedUser principal = toPrincipal(user);
        String token = jwtService.generateToken(principal);
        List<Company> companies = companyRepo.findByTenantIdOrderByCreatedAtDesc(tenant.getId());
        return Map.of(
                "accessToken", token,
                "tokenType", "Bearer",
                "expiresInMinutes", jwtService.getExpirationMinutes(),
                "tenant", tenant,
                "companies", companies,
                "user", user
        );
    }

    @GetMapping("/auth/me")
    public Map<String, Object> me() {
        AuthenticatedUser u = TenantContext.requireUser();
        UserAccount user = userRepo.findByIdAndTenantId(u.userId(), u.tenantId())
                .orElseThrow(() -> ApiException.notFound("User not found"));
        Tenant tenant = tenantRepo.findById(u.tenantId()).orElseThrow();
        List<Company> companies = companyRepo.findByTenantIdOrderByCreatedAtDesc(u.tenantId());
        return Map.of("user", user, "tenant", tenant, "companies", companies, "permissions", u.permissions());
    }

    @GetMapping("/users")
    public List<UserAccount> listUsers() {
        return userRepo.findByTenantIdOrderByCreatedAtDesc(TenantContext.requireTenantId());
    }

    @PostMapping("/users")
    @Transactional
    public UserAccount createUser(@Valid @RequestBody CreateUserReq req) {
        AuthenticatedUser actor = TenantContext.requireUser();
        if (!actor.hasPermission("users:write")) {
            throw ApiException.forbidden("Permission required: users:write");
        }
        UserAccount u = new UserAccount();
        u.setTenantId(actor.tenantId());
        u.setCompanyId(actor.companyId());
        u.setUsername(req.username().trim().toLowerCase());
        u.setEmail(req.email().trim().toLowerCase());
        u.setFullName(req.fullName().trim());
        u.setRoleCode(req.roleCode().trim().toUpperCase());
        u.setPasswordHash(passwordEncoder.encode(req.password()));
        u.setEmployeeId(req.employeeId());
        u.setClientId(req.clientId());
        u.setVendorId(req.vendorId());
        u = userRepo.save(u);
        auditService.record(actor.tenantId(), "USERS", "CREATE", "USER", u.getId().toString(),
                "User created", "{\"role\":\"" + u.getRoleCode() + "\"}");
        return u;
    }

    @GetMapping("/roles")
    public List<Map<String, Object>> listRoles() {
        return List.of(
                Map.of("code", "PLATFORM_ADMIN", "name", "Platform Admin", "scope", "ALL_TENANTS"),
                Map.of("code", "COMPANY_OWNER", "name", "Company Owner", "scope", "TENANT_FULL"),
                Map.of("code", "HR", "name", "HR Manager", "scope", "PEOPLE_ATTENDANCE_LEAVE"),
                Map.of("code", "PAYROLL", "name", "Payroll Officer", "scope", "PAYROLL_STATUTORY"),
                Map.of("code", "FINANCE", "name", "Finance & Billing", "scope", "INVOICES_RECEIPTS_ACCOUNTS"),
                Map.of("code", "BRANCH_MANAGER", "name", "Branch Manager", "scope", "SCOPED_BRANCH"),
                Map.of("code", "SUPERVISOR", "name", "Site Supervisor", "scope", "SCOPED_SITE"),
                Map.of("code", "EMPLOYEE", "name", "Employee Self-Service", "scope", "SELF_ONLY"),
                Map.of("code", "CLIENT", "name", "Client Portal", "scope", "SCOPED_CLIENT"),
                Map.of("code", "VENDOR", "name", "Vendor Portal", "scope", "SCOPED_VENDOR"),
                Map.of("code", "AUDITOR", "name", "Read-Only Auditor", "scope", "READ_ONLY")
        );
    }

    @GetMapping("/audit-logs")
    public List<AuditLog> auditLogs() {
        return auditLogRepo.findTop100ByTenantIdOrderByCreatedAtDesc(TenantContext.requireTenantId());
    }

    @GetMapping("/login-history")
    public List<LoginHistory> loginHistory() {
        return loginHistoryRepo.findTop50ByTenantIdOrderByCreatedAtDesc(TenantContext.requireTenantId());
    }

    private AuthenticatedUser toPrincipal(UserAccount u) {
        Set<String> perms = switch (u.getRoleCode()) {
            case "PLATFORM_ADMIN", "COMPANY_OWNER" -> Set.of("*");
            case "HR" -> Set.of("employees:read", "employees:write", "attendance:read", "attendance:write", "onboarding:write");
            case "PAYROLL" -> Set.of("employees:read", "attendance:read", "payroll:read", "payroll:write", "payroll:approve", "compliance:read");
            case "FINANCE" -> Set.of("billing:read", "billing:write", "billing:approve", "payroll:read", "accounts:read", "accounts:write");
            case "AUDITOR" -> Set.of("employees:read", "attendance:read", "payroll:read", "billing:read", "compliance:read", "audit:read");
            case "EMPLOYEE" -> Set.of("portal:employee");
            case "CLIENT" -> Set.of("portal:client");
            case "SUPERVISOR" -> Set.of("portal:supervisor", "attendance:read", "attendance:write");
            case "VENDOR" -> Set.of("portal:vendor");
            default -> Set.of("employees:read");
        };
        return new AuthenticatedUser(
                u.getId(), u.getTenantId(), u.getCompanyId(), u.getUsername(), u.getEmail(),
                u.getFullName(), u.getRoleCode(), u.getEmployeeId(), u.getClientId(), u.getVendorId(), perms
        );
    }
}
