package com.workpulse.agency;

import com.workpulse.auth.AuthRepositories;
import com.workpulse.auth.Company;
import com.workpulse.common.ApiException;
import com.workpulse.common.AuditService;
import com.workpulse.common.MaskingUtils;
import com.workpulse.common.TenantContext;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;

import jakarta.persistence.LockModeType;
import java.time.Instant;
import java.util.*;

@RestController
@RequestMapping("/api/v1")
public class AgencyController {

    public interface ZoneRepo extends JpaRepository<AgencyEntities.Zone, UUID> {
        List<AgencyEntities.Zone> findByTenantIdOrderByNameAsc(UUID tenantId);
    }
    public interface BranchRepo extends JpaRepository<AgencyEntities.Branch, UUID> {
        List<AgencyEntities.Branch> findByTenantIdOrderByNameAsc(UUID tenantId);
        Optional<AgencyEntities.Branch> findByIdAndTenantId(UUID id, UUID tenantId);
    }
    public interface BankRepo extends JpaRepository<AgencyEntities.AgencyBankAccount, UUID> {
        List<AgencyEntities.AgencyBankAccount> findByTenantId(UUID tenantId);
    }
    public interface AttrRepo extends JpaRepository<AgencyEntities.MasterAttribute, UUID> {
        List<AgencyEntities.MasterAttribute> findByTenantIdOrderByCategoryAscSortOrderAsc(UUID tenantId);
        List<AgencyEntities.MasterAttribute> findByTenantIdAndCategoryOrderBySortOrderAsc(UUID tenantId, String category);
    }
    public interface SeriesRepo extends JpaRepository<AgencyEntities.NumberSeries, UUID> {
        List<AgencyEntities.NumberSeries> findByTenantIdOrderByModuleAsc(UUID tenantId);
        @Lock(LockModeType.PESSIMISTIC_WRITE)
        Optional<AgencyEntities.NumberSeries> findByTenantIdAndModuleAndBranchCodeAndFinancialYear(
                UUID tenantId, String module, String branchCode, String financialYear);
    }

    private final AuthRepositories.CompanyRepo companyRepo;
    private final ZoneRepo zoneRepo;
    private final BranchRepo branchRepo;
    private final BankRepo bankRepo;
    private final AttrRepo attrRepo;
    private final SeriesRepo seriesRepo;
    private final AuditService auditService;

    public AgencyController(AuthRepositories.CompanyRepo companyRepo, ZoneRepo zoneRepo, BranchRepo branchRepo,
                            BankRepo bankRepo, AttrRepo attrRepo, SeriesRepo seriesRepo, AuditService auditService) {
        this.companyRepo = companyRepo;
        this.zoneRepo = zoneRepo;
        this.branchRepo = branchRepo;
        this.bankRepo = bankRepo;
        this.attrRepo = attrRepo;
        this.seriesRepo = seriesRepo;
        this.auditService = auditService;
    }

    @GetMapping("/agency/companies")
    public List<Company> listCompanies() {
        return companyRepo.findByTenantIdOrderByCreatedAtDesc(TenantContext.requireTenantId());
    }

    @PostMapping("/agency/companies")
    @Transactional
    public Company saveCompany(@RequestBody Company req) {
        UUID tenantId = TenantContext.requireTenantId();
        Company c = req.getId() != null
                ? companyRepo.findByIdAndTenantId(req.getId(), tenantId).orElseThrow(() -> ApiException.notFound("Company not found"))
                : new Company();
        c.setTenantId(tenantId);
        c.setCode(req.getCode().trim().toUpperCase());
        c.setLegalName(req.getLegalName());
        c.setTradeName(req.getTradeName());
        c.setShortName(req.getShortName());
        c.setIndustry(req.getIndustry());
        c.setEmail(req.getEmail());
        c.setPhone(req.getPhone());
        c.setAddressLine1(req.getAddressLine1());
        c.setCity(req.getCity());
        c.setState(req.getState());
        c.setPinCode(req.getPinCode());
        c.setPan(req.getPan());
        c.setTan(req.getTan());
        c.setGstin(req.getGstin());
        c.setCin(req.getCin());
        c.setPfCode(req.getPfCode());
        c.setEsicCode(req.getEsicCode());
        c.setCurrency(req.getCurrency() != null ? req.getCurrency() : "INR");
        c.setTimezone(req.getTimezone() != null ? req.getTimezone() : "Asia/Kolkata");
        c.setUpdatedAt(Instant.now());
        c = companyRepo.save(c);
        auditService.record(tenantId, "AGENCY", "SAVE_COMPANY", "COMPANY", c.getId().toString(), "Company profile saved", "{}");
        return c;
    }

    @GetMapping("/agency/zones")
    public List<AgencyEntities.Zone> listZones() {
        return zoneRepo.findByTenantIdOrderByNameAsc(TenantContext.requireTenantId());
    }

    @PostMapping("/agency/zones")
    @Transactional
    public AgencyEntities.Zone createZone(@RequestBody AgencyEntities.Zone z) {
        z.setId(UUID.randomUUID());
        z.setTenantId(TenantContext.requireTenantId());
        return zoneRepo.save(z);
    }

    @GetMapping("/agency/branches")
    public List<AgencyEntities.Branch> listBranches() {
        return branchRepo.findByTenantIdOrderByNameAsc(TenantContext.requireTenantId());
    }

    @PostMapping("/agency/branches")
    @Transactional
    public AgencyEntities.Branch createBranch(@RequestBody AgencyEntities.Branch b) {
        b.setId(UUID.randomUUID());
        b.setTenantId(TenantContext.requireTenantId());
        return branchRepo.save(b);
    }

    @GetMapping("/agency/banks")
    public List<AgencyEntities.AgencyBankAccount> listBanks() {
        return bankRepo.findByTenantId(TenantContext.requireTenantId());
    }

    @PostMapping("/agency/banks")
    @Transactional
    public AgencyEntities.AgencyBankAccount createBank(@RequestBody Map<String, Object> req) {
        UUID tenantId = TenantContext.requireTenantId();
        String rawAccount = String.valueOf(req.getOrDefault("accountNumber", ""));
        String confirm = String.valueOf(req.getOrDefault("confirmAccountNumber", rawAccount));
        if (!rawAccount.equals(confirm)) {
            throw ApiException.badRequest("ACCOUNT_MISMATCH", "Account number confirmation does not match");
        }
        AgencyEntities.AgencyBankAccount b = new AgencyEntities.AgencyBankAccount();
        b.setTenantId(tenantId);
        b.setAccountHolder(String.valueOf(req.getOrDefault("accountHolder", "")));
        b.setBankName(String.valueOf(req.getOrDefault("bankName", "")));
        b.setBranchName(String.valueOf(req.getOrDefault("branchName", "")));
        b.setAccountNumberMasked(MaskingUtils.maskAccount(rawAccount));
        b.setAccountNumberEnc(Base64.getEncoder().encodeToString(rawAccount.getBytes()));
        b.setIfsc(String.valueOf(req.getOrDefault("ifsc", "")).toUpperCase());
        b.setAccountType(String.valueOf(req.getOrDefault("accountType", "CURRENT")));
        b.setDefaultBilling(Boolean.parseBoolean(String.valueOf(req.getOrDefault("defaultBilling", "false"))));
        b.setDefaultSalary(Boolean.parseBoolean(String.valueOf(req.getOrDefault("defaultSalary", "false"))));
        return bankRepo.save(b);
    }

    @GetMapping("/attributes")
    public List<AgencyEntities.MasterAttribute> listAttributes(@RequestParam(required = false) String category) {
        UUID tenantId = TenantContext.requireTenantId();
        if (category != null && !category.isBlank()) {
            return attrRepo.findByTenantIdAndCategoryOrderBySortOrderAsc(tenantId, category.toUpperCase());
        }
        return attrRepo.findByTenantIdOrderByCategoryAscSortOrderAsc(tenantId);
    }

    @PostMapping("/attributes")
    @Transactional
    public AgencyEntities.MasterAttribute createAttribute(@RequestBody AgencyEntities.MasterAttribute a) {
        a.setId(UUID.randomUUID());
        a.setTenantId(TenantContext.requireTenantId());
        a.setCategory(a.getCategory().trim().toUpperCase());
        a.setCode(a.getCode().trim().toUpperCase());
        return attrRepo.save(a);
    }

    @GetMapping("/attributes/number-series")
    public List<AgencyEntities.NumberSeries> listSeries() {
        return seriesRepo.findByTenantIdOrderByModuleAsc(TenantContext.requireTenantId());
    }

    @PostMapping("/attributes/number-series")
    @Transactional
    public AgencyEntities.NumberSeries saveSeries(@RequestBody AgencyEntities.NumberSeries s) {
        s.setId(UUID.randomUUID());
        s.setTenantId(TenantContext.requireTenantId());
        s.setModule(s.getModule().trim().toUpperCase());
        return seriesRepo.save(s);
    }

    @PostMapping("/attributes/number-series/next")
    @Transactional
    public Map<String, Object> nextNumber(@RequestParam String module,
                                          @RequestParam(defaultValue = "ALL") String branchCode,
                                          @RequestParam String financialYear) {
        UUID tenantId = TenantContext.requireTenantId();
        AgencyEntities.NumberSeries s = seriesRepo
                .findByTenantIdAndModuleAndBranchCodeAndFinancialYear(tenantId, module.toUpperCase(), branchCode, financialYear)
                .orElseGet(() -> {
                    AgencyEntities.NumberSeries n = new AgencyEntities.NumberSeries();
                    n.setTenantId(tenantId);
                    n.setModule(module.toUpperCase());
                    n.setBranchCode(branchCode);
                    n.setFinancialYear(financialYear);
                    n.setPrefix(module.substring(0, Math.min(3, module.length())).toUpperCase() + "-" + financialYear + "-");
                    n.setPadding(5);
                    n.setStartValue(1);
                    n.setCurrentValue(0);
                    return seriesRepo.save(n);
                });
        long next = Math.max(s.getCurrentValue() + 1, s.getStartValue());
        s.setCurrentValue(next);
        seriesRepo.save(s);
        String formatted = s.getPrefix() + String.format("%0" + s.getPadding() + "d", next) + s.getSuffix();
        return Map.of("number", formatted, "sequence", next, "module", s.getModule());
    }
}
