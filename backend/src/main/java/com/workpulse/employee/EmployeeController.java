package com.workpulse.employee;

import com.workpulse.common.*;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.*;

@RestController
@RequestMapping("/api/v1")
public class EmployeeController {

    public interface CandidateRepo extends JpaRepository<EmployeeEntities.Candidate, UUID> {
        List<EmployeeEntities.Candidate> findByTenantIdOrderByFullNameAsc(UUID tenantId);
        Optional<EmployeeEntities.Candidate> findByIdAndTenantId(UUID id, UUID tenantId);
    }
    public interface EmployeeRepo extends JpaRepository<EmployeeEntities.Employee, UUID> {
        List<EmployeeEntities.Employee> findByTenantIdOrderByEmployeeCodeAsc(UUID tenantId);
        Optional<EmployeeEntities.Employee> findByIdAndTenantId(UUID id, UUID tenantId);
        List<EmployeeEntities.Employee> findByTenantIdAndClientId(UUID tenantId, UUID clientId);
        long countByTenantIdAndStatus(UUID tenantId, String status);
    }
    public interface TxnRepo extends JpaRepository<EmployeeEntities.EmployeeTransaction, UUID> {
        List<EmployeeEntities.EmployeeTransaction> findByTenantIdOrderByPeriodYearDescPeriodMonthDesc(UUID tenantId);
        List<EmployeeEntities.EmployeeTransaction> findByTenantIdAndEmployeeIdAndPeriodYearAndPeriodMonthAndStatus(
                UUID tenantId, UUID employeeId, int year, int month, String status);
    }
    public interface ExitRepo extends JpaRepository<EmployeeEntities.EmployeeExit, UUID> {
        List<EmployeeEntities.EmployeeExit> findByTenantId(UUID tenantId);
    }

    private final CandidateRepo candidateRepo;
    private final EmployeeRepo empRepo;
    private final TxnRepo txnRepo;
    private final ExitRepo exitRepo;
    private final AuditService auditService;

    public EmployeeController(CandidateRepo candidateRepo, EmployeeRepo empRepo, TxnRepo txnRepo,
                              ExitRepo exitRepo, AuditService auditService) {
        this.candidateRepo = candidateRepo;
        this.empRepo = empRepo;
        this.txnRepo = txnRepo;
        this.exitRepo = exitRepo;
        this.auditService = auditService;
    }

    @GetMapping("/onboarding/candidates")
    public List<EmployeeEntities.Candidate> listCandidates() {
        return candidateRepo.findByTenantIdOrderByFullNameAsc(TenantContext.requireTenantId());
    }

    @PostMapping("/onboarding/candidates")
    @Transactional
    public EmployeeEntities.Candidate createCandidate(@RequestBody EmployeeEntities.Candidate c) {
        UUID tenantId = TenantContext.requireTenantId();
        c.setId(UUID.randomUUID());
        c.setTenantId(tenantId);
        c.setCandidateCode(c.getCandidateCode().trim().toUpperCase());
        return candidateRepo.save(c);
    }

    @PostMapping("/onboarding/candidates/{id}/convert")
    @Transactional
    public EmployeeEntities.Employee convertCandidate(@PathVariable UUID id) {
        AuthenticatedUser user = TenantContext.requireUser();
        var cand = candidateRepo.findByIdAndTenantId(id, user.tenantId())
                .orElseThrow(() -> ApiException.notFound("Candidate not found"));
        if (cand.getConvertedEmployeeId() != null) {
            return empRepo.findByIdAndTenantId(cand.getConvertedEmployeeId(), user.tenantId())
                    .orElseThrow(() -> ApiException.notFound("Converted employee missing"));
        }
        EmployeeEntities.Employee e = new EmployeeEntities.Employee();
        e.setTenantId(user.tenantId());
        e.setCompanyId(user.companyId());
        e.setBranchId(cand.getBranchId());
        e.setClientId(cand.getClientId());
        e.setEmployeeCode("EMP-" + cand.getCandidateCode());
        String[] parts = cand.getFullName().trim().split("\\s+", 2);
        e.setFirstName(parts[0]);
        e.setLastName(parts.length > 1 ? parts[1] : "");
        e.setFullName(cand.getFullName().trim());
        e.setPhone(cand.getPhone());
        e.setEmail(cand.getEmail());
        e.setGender(cand.getGender());
        e.setDob(cand.getDob());
        e.setDesignation(cand.getPositionApplied());
        e.setDoj(LocalDate.now());
        e.setCreatedByName(user.fullName());
        e = empRepo.save(e);

        cand.setConvertedEmployeeId(e.getId());
        cand.setStatus("CONVERTED");
        candidateRepo.save(cand);
        auditService.record(user.tenantId(), "ONBOARDING", "CONVERT_CANDIDATE", "EMPLOYEE", e.getId().toString(),
                "Idempotent candidate conversion", "{}");
        return e;
    }

    @GetMapping("/employees")
    public List<EmployeeEntities.Employee> listEmployees(
            @RequestParam(required = false) UUID clientId,
            @RequestParam(required = false) Boolean missingUan,
            @RequestParam(required = false) String status) {
        UUID tenantId = TenantContext.requireTenantId();
        List<EmployeeEntities.Employee> list = clientId != null
                ? empRepo.findByTenantIdAndClientId(tenantId, clientId)
                : empRepo.findByTenantIdOrderByEmployeeCodeAsc(tenantId);
        return list.stream()
                .filter(e -> status == null || status.isBlank() || status.equalsIgnoreCase(e.getStatus()))
                .filter(e -> !Boolean.TRUE.equals(missingUan) || e.getUan() == null || e.getUan().isBlank())
                .toList();
    }

    @GetMapping("/employees/{id}")
    public EmployeeEntities.Employee getEmployee(@PathVariable UUID id) {
        return empRepo.findByIdAndTenantId(id, TenantContext.requireTenantId())
                .orElseThrow(() -> ApiException.notFound("Employee not found"));
    }

    @PostMapping("/employees")
    @Transactional
    public EmployeeEntities.Employee createEmployee(@RequestBody EmployeeEntities.Employee e) {
        AuthenticatedUser user = TenantContext.requireUser();
        e.setId(UUID.randomUUID());
        e.setTenantId(user.tenantId());
        if (e.getCompanyId() == null) e.setCompanyId(user.companyId());
        e.setEmployeeCode(e.getEmployeeCode().trim().toUpperCase());
        if (e.getFullName() == null || e.getFullName().isBlank()) {
            e.setFullName((e.getFirstName() + " " + (e.getLastName() != null ? e.getLastName() : "")).trim());
        }
        if (e.getPanMasked() != null && !e.getPanMasked().contains("X")) {
            e.setPanMasked(MaskingUtils.maskPan(e.getPanMasked()));
        }
        if (e.getAadhaarMasked() != null && !e.getAadhaarMasked().contains("X")) {
            e.setAadhaarMasked(MaskingUtils.maskAadhaar(e.getAadhaarMasked()));
        }
        if (e.getBankAccountMasked() != null && !e.getBankAccountMasked().contains("X")) {
            e.setBankAccountMasked(MaskingUtils.maskAccount(e.getBankAccountMasked()));
        }
        if (e.getDoj() == null) e.setDoj(LocalDate.now());
        if (e.getClientId() == null) e.setInternalOnly(true);
        e.setCreatedByName(user.fullName());
        e = empRepo.save(e);
        auditService.record(user.tenantId(), "EMPLOYEES", "CREATE", "EMPLOYEE", e.getId().toString(), "Employee created", "{}");
        return e;
    }

    @PutMapping("/employees/{id}")
    @Transactional
    public EmployeeEntities.Employee updateEmployee(@PathVariable UUID id, @RequestBody EmployeeEntities.Employee req) {
        UUID tenantId = TenantContext.requireTenantId();
        var e = empRepo.findByIdAndTenantId(id, tenantId).orElseThrow(() -> ApiException.notFound("Employee not found"));
        e.setDesignation(req.getDesignation());
        e.setDepartment(req.getDepartment());
        e.setClientId(req.getClientId());
        e.setContractId(req.getContractId());
        e.setInternalOnly(req.getClientId() == null);
        e.setMonthlyGross(req.getMonthlyGross());
        e.setMonthlyBasic(req.getMonthlyBasic());
        e.setMonthlyDa(req.getMonthlyDa());
        e.setMonthlyHra(req.getMonthlyHra());
        e.setMonthlyAllowances(req.getMonthlyAllowances());
        e.setMonthlyBillingRate(req.getMonthlyBillingRate());
        e.setExtraEmployerCost(req.getExtraEmployerCost());
        e.setOtPayRate(req.getOtPayRate());
        e.setOtBillRate(req.getOtBillRate());
        e.setSalaryDivisor(req.getSalaryDivisor());
        e.setUan(req.getUan());
        e.setEsicNumber(req.getEsicNumber());
        e.setBankVerified(req.isBankVerified());
        e.setKycVerified(req.isKycVerified());
        e.setStatus(req.getStatus());
        e.setProfileTabsJson(req.getProfileTabsJson());
        return empRepo.save(e);
    }

    @GetMapping("/employee-transactions")
    public List<EmployeeEntities.EmployeeTransaction> listTransactions() {
        return txnRepo.findByTenantIdOrderByPeriodYearDescPeriodMonthDesc(TenantContext.requireTenantId());
    }

    @PostMapping("/employee-transactions")
    @Transactional
    public EmployeeEntities.EmployeeTransaction createTransaction(@RequestBody EmployeeEntities.EmployeeTransaction t) {
        UUID tenantId = TenantContext.requireTenantId();
        empRepo.findByIdAndTenantId(t.getEmployeeId(), tenantId)
                .orElseThrow(() -> ApiException.notFound("Employee not found in tenant"));
        t.setId(UUID.randomUUID());
        t.setTenantId(tenantId);
        t.setTxnCategory(t.getTxnCategory().trim().toUpperCase());
        if (t.getInstallmentAmount() == null || t.getInstallmentAmount().compareTo(BigDecimal.ZERO) == 0) {
            t.setInstallmentAmount(t.getTotalAmount());
        }
        t.setOutstandingAmount(t.getTotalAmount().subtract(MaskingUtils.bd(t.getPaidAmount())));
        return txnRepo.save(t);
    }

    @GetMapping("/exits")
    public List<EmployeeEntities.EmployeeExit> listExits() {
        return exitRepo.findByTenantId(TenantContext.requireTenantId());
    }

    @PostMapping("/exits/calculate-fnf")
    @Transactional
    public EmployeeEntities.EmployeeExit createExit(@RequestBody EmployeeEntities.EmployeeExit x) {
        UUID tenantId = TenantContext.requireTenantId();
        empRepo.findByIdAndTenantId(x.getEmployeeId(), tenantId)
                .orElseThrow(() -> ApiException.notFound("Employee not found in tenant"));
        x.setId(UUID.randomUUID());
        x.setTenantId(tenantId);
        BigDecimal earnings = MaskingUtils.bd(x.getPendingWages())
                .add(MaskingUtils.bd(x.getOtAmount()))
                .add(MaskingUtils.bd(x.getLeaveEncashment()))
                .add(MaskingUtils.bd(x.getBonusGratuity()));
        x.setNetSettlement(earnings.subtract(MaskingUtils.bd(x.getRecoveries())));
        return exitRepo.save(x);
    }
}
