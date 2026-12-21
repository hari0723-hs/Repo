package com.workpulse.common;

import com.workpulse.auth.AuthRepositories;
import com.workpulse.auth.Company;
import com.workpulse.auth.Tenant;
import com.workpulse.auth.UserAccount;
import com.workpulse.customer.CustomerController;
import com.workpulse.customer.CustomerEntities;
import com.workpulse.employee.EmployeeController;
import com.workpulse.employee.EmployeeEntities;
import com.workpulse.attendance.AttendanceController;
import com.workpulse.attendance.AttendanceEntities;
import com.workpulse.payroll.PayrollEngineService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Profile;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.security.SecureRandom;
import java.time.LocalDate;
import java.util.Base64;

/**
 * Seeds isolated synthetic demo data ONLY when profile=dev and workpulse.seed.demo=true.
 * Never creates a shared default password in production.
 */
@Component
@Profile("dev")
public class DevSeedRunner implements CommandLineRunner {

    private static final Logger log = LoggerFactory.getLogger(DevSeedRunner.class);

    private final boolean enabled;
    private final String companyCode;
    private final String adminEmail;
    private final String configuredPassword;
    private final AuthRepositories.TenantRepo tenantRepo;
    private final AuthRepositories.CompanyRepo companyRepo;
    private final AuthRepositories.UserRepo userRepo;
    private final CustomerController.ClientRepo clientRepo;
    private final EmployeeController.EmployeeRepo empRepo;
    private final AttendanceController.AttRepo attRepo;
    private final PayrollEngineService payrollService;
    private final PasswordEncoder passwordEncoder;

    public DevSeedRunner(
            @Value("${workpulse.seed.demo:false}") boolean enabled,
            @Value("${workpulse.seed.demo-company-code:DEMO}") String companyCode,
            @Value("${workpulse.seed.demo-admin-email:admin@workpulse.local}") String adminEmail,
            @Value("${workpulse.seed.demo-admin-password:}") String configuredPassword,
            AuthRepositories.TenantRepo tenantRepo,
            AuthRepositories.CompanyRepo companyRepo,
            AuthRepositories.UserRepo userRepo,
            CustomerController.ClientRepo clientRepo,
            EmployeeController.EmployeeRepo empRepo,
            AttendanceController.AttRepo attRepo,
            PayrollEngineService payrollService,
            PasswordEncoder passwordEncoder) {
        this.enabled = enabled;
        this.companyCode = companyCode;
        this.adminEmail = adminEmail;
        this.configuredPassword = configuredPassword;
        this.tenantRepo = tenantRepo;
        this.companyRepo = companyRepo;
        this.userRepo = userRepo;
        this.clientRepo = clientRepo;
        this.empRepo = empRepo;
        this.attRepo = attRepo;
        this.payrollService = payrollService;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    public void run(String... args) {
        if (!enabled || tenantRepo.findByCodeIgnoreCase(companyCode).isPresent()) return;

        String devPass = configuredPassword;
        if (devPass == null || devPass.isBlank()) {
            byte[] buf = new byte[12];
            new SecureRandom().nextBytes(buf);
            devPass = Base64.getUrlEncoder().withoutPadding().encodeToString(buf);
            log.info("DEV SEED generated one-time admin login -> Company: {}, Email: {}, Password: {}",
                    companyCode, adminEmail, devPass);
        } else {
            log.info("DEV SEED created dev-only admin login -> Company: {}, Email: {} (override via WORKPULSE_DEMO_ADMIN_PASSWORD)",
                    companyCode, adminEmail);
        }

        Tenant t = new Tenant();
        t.setCode(companyCode);
        t.setName("WorkPulse Demo Staffing Pvt Ltd");
        t = tenantRepo.save(t);

        Company c = new Company();
        c.setTenantId(t.getId());
        c.setCode(companyCode);
        c.setLegalName("WorkPulse Demo Staffing Pvt Ltd");
        c.setTradeName("WorkPulse Demo");
        c.setShortName("WP-DEMO");
        c.setCity("Pune");
        c.setState("Maharashtra");
        c = companyRepo.save(c);

        UserAccount u = new UserAccount();
        u.setTenantId(t.getId());
        u.setCompanyId(c.getId());
        u.setUsername(adminEmail);
        u.setEmail(adminEmail);
        u.setFullName("Demo Admin");
        u.setRoleCode("COMPANY_OWNER");
        u.setPasswordHash(passwordEncoder.encode(devPass));
        userRepo.save(u);

        CustomerEntities.Client client = new CustomerEntities.Client();
        client.setTenantId(t.getId());
        client.setCode("ACME-PUNE");
        client.setName("Acme Manufacturing Plant (Synthetic)");
        client.setSiteName("Chakan MIDC Unit 2");
        client.setState("Maharashtra");
        client = clientRepo.save(client);

        EmployeeEntities.Employee e1 = new EmployeeEntities.Employee();
        e1.setTenantId(t.getId());
        e1.setCompanyId(c.getId());
        e1.setClientId(client.getId());
        e1.setEmployeeCode("EMP-1001");
        e1.setFirstName("Aarav");
        e1.setLastName("Patil");
        e1.setFullName("Aarav Patil");
        e1.setDesignation("Security Supervisor");
        e1.setDepartment("Operations");
        e1.setDoj(LocalDate.of(2025, 1, 1));
        e1.setMonthlyGross(BigDecimal.valueOf(26000));
        e1.setMonthlyBasic(BigDecimal.valueOf(26000));
        e1.setMonthlyBillingRate(BigDecimal.valueOf(39000));
        e1.setExtraEmployerCost(BigDecimal.valueOf(2300));
        e1.setOtPayRate(BigDecimal.valueOf(150));
        e1.setOtBillRate(BigDecimal.valueOf(200));
        e1.setSalaryDivisor(BigDecimal.valueOf(26));
        e1.setPanMasked("XXXXX1234F");
        e1.setAadhaarMasked("XXXX-XXXX-4321");
        e1.setBankAccountMasked("XXXXXX7890");
        e1.setBankVerified(true);
        e1.setKycVerified(true);
        e1 = empRepo.save(e1);

        AttendanceEntities.AttendanceRecord a1 = new AttendanceEntities.AttendanceRecord();
        a1.setTenantId(t.getId());
        a1.setEmployeeId(e1.getId());
        a1.setClientId(client.getId());
        a1.setPeriodYear(2026);
        a1.setPeriodMonth(12);
        a1.setSalaryDays(BigDecimal.valueOf(26));
        a1.setPresentDays(BigDecimal.valueOf(24));
        a1.setPaidDays(BigDecimal.valueOf(24));
        a1.setBillableDays(BigDecimal.valueOf(25));
        a1.setOtHours(BigDecimal.valueOf(2));
        a1.setOtBillHours(BigDecimal.valueOf(2));
        a1.setStatus("APPROVED");
        attRepo.save(a1);

        payrollService.calculateRun(t.getId(), 2026, 12, client.getId(), "REGULAR", "DEMO-202612", "Synthetic dev demo run");
    }
}
