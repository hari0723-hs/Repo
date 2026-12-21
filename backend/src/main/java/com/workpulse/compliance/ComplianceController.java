package com.workpulse.compliance;

import com.workpulse.common.ApiException;
import com.workpulse.common.TenantContext;
import jakarta.persistence.*;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.*;

@RestController
@RequestMapping("/api/v1/compliance")
public class ComplianceController {

    @Entity @Table(name = "compliance_rules")
    public static class ComplianceRule {
        @Id private UUID id = UUID.randomUUID();
        @Column(name = "tenant_id") private UUID tenantId;
        private String country = "IN";
        private String jurisdiction = "CENTRAL";
        @Column(name = "act_code", nullable = false) private String actCode;
        @Column(name = "rule_name", nullable = false) private String ruleName;
        @Column(name = "notification_number") private String notificationNumber;
        @Column(name = "source_url") private String sourceUrl;
        @Column(name = "effective_from", nullable = false) private LocalDate effectiveFrom = LocalDate.now();
        @Column(name = "parameters_json", columnDefinition = "TEXT") private String parametersJson = "{}";
        private boolean verified = false;
        @Column(name = "reviewed_by") private String reviewedBy;
        private String status = "ACTIVE";

        public UUID getId() { return id; } public void setId(UUID id) { this.id = id; }
        public UUID getTenantId() { return tenantId; } public void setTenantId(UUID v) { this.tenantId = v; }
        public String getCountry() { return country; } public void setCountry(String v) { this.country = v; }
        public String getJurisdiction() { return jurisdiction; } public void setJurisdiction(String v) { this.jurisdiction = v; }
        public String getActCode() { return actCode; } public void setActCode(String v) { this.actCode = v; }
        public String getRuleName() { return ruleName; } public void setRuleName(String v) { this.ruleName = v; }
        public String getNotificationNumber() { return notificationNumber; } public void setNotificationNumber(String v) { this.notificationNumber = v; }
        public String getSourceUrl() { return sourceUrl; } public void setSourceUrl(String v) { this.sourceUrl = v; }
        public LocalDate getEffectiveFrom() { return effectiveFrom; } public void setEffectiveFrom(LocalDate v) { this.effectiveFrom = v; }
        public String getParametersJson() { return parametersJson; } public void setParametersJson(String v) { this.parametersJson = v; }
        public boolean isVerified() { return verified; } public void setVerified(boolean v) { this.verified = v; }
        public String getReviewedBy() { return reviewedBy; } public void setReviewedBy(String v) { this.reviewedBy = v; }
        public String getStatus() { return status; } public void setStatus(String v) { this.status = v; }
    }

    @Entity @Table(name = "compliance_challans")
    public static class ComplianceChallan {
        @Id private UUID id = UUID.randomUUID();
        @Column(name = "tenant_id", nullable = false) private UUID tenantId;
        @Column(nullable = false) private String department;
        @Column(name = "period_year", nullable = false) private int periodYear;
        @Column(name = "period_month", nullable = false) private int periodMonth;
        @Column(name = "challan_number") private String challanNumber;
        @Column(precision = 19, scale = 4) private BigDecimal amount = BigDecimal.ZERO;
        @Column(name = "due_date") private LocalDate dueDate;
        @Column(name = "paid_date") private LocalDate paidDate;
        @Column(name = "receipt_ref") private String receiptRef;
        private String status = "GENERATED";

        public UUID getId() { return id; } public void setId(UUID id) { this.id = id; }
        public UUID getTenantId() { return tenantId; } public void setTenantId(UUID v) { this.tenantId = v; }
        public String getDepartment() { return department; } public void setDepartment(String v) { this.department = v; }
        public int getPeriodYear() { return periodYear; } public void setPeriodYear(int v) { this.periodYear = v; }
        public int getPeriodMonth() { return periodMonth; } public void setPeriodMonth(int v) { this.periodMonth = v; }
        public String getChallanNumber() { return challanNumber; } public void setChallanNumber(String v) { this.challanNumber = v; }
        public BigDecimal getAmount() { return amount; } public void setAmount(BigDecimal v) { this.amount = v; }
        public LocalDate getDueDate() { return dueDate; } public void setDueDate(LocalDate v) { this.dueDate = v; }
        public LocalDate getPaidDate() { return paidDate; } public void setPaidDate(LocalDate v) { this.paidDate = v; }
        public String getReceiptRef() { return receiptRef; } public void setReceiptRef(String v) { this.receiptRef = v; }
        public String getStatus() { return status; } public void setStatus(String v) { this.status = v; }
    }

    public interface RuleRepo extends JpaRepository<ComplianceRule, UUID> {
        List<ComplianceRule> findByTenantIdOrderByActCodeAscEffectiveFromDesc(UUID tenantId);
    }
    public interface ChallanRepo extends JpaRepository<ComplianceChallan, UUID> {
        List<ComplianceChallan> findByTenantIdOrderByPeriodYearDescPeriodMonthDesc(UUID tenantId);
    }

    private final RuleRepo ruleRepo;
    private final ChallanRepo challanRepo;

    public ComplianceController(RuleRepo ruleRepo, ChallanRepo challanRepo) {
        this.ruleRepo = ruleRepo;
        this.challanRepo = challanRepo;
    }

    @GetMapping("/rules")
    public List<ComplianceRule> listRules() {
        return ruleRepo.findByTenantIdOrderByActCodeAscEffectiveFromDesc(TenantContext.requireTenantId());
    }

    @PostMapping("/rules")
    @Transactional
    public ComplianceRule saveRule(@RequestBody ComplianceRule r) {
        r.setId(UUID.randomUUID());
        r.setTenantId(TenantContext.requireTenantId());
        // Unverified by default until compliance reviewer signs off with official source URL
        r.setVerified(false);
        return ruleRepo.save(r);
    }

    @GetMapping("/challans")
    public List<ComplianceChallan> listChallans() {
        return challanRepo.findByTenantIdOrderByPeriodYearDescPeriodMonthDesc(TenantContext.requireTenantId());
    }

    @PostMapping("/challans")
    @Transactional
    public ComplianceChallan createChallan(@RequestBody ComplianceChallan c) {
        c.setId(UUID.randomUUID());
        c.setTenantId(TenantContext.requireTenantId());
        return challanRepo.save(c);
    }

    @PostMapping("/generate-package")
    public Map<String, Object> generatePackage(@RequestParam int year, @RequestParam int month, @RequestParam(defaultValue = "false") boolean productionFiling) {
        UUID tenantId = TenantContext.requireTenantId();
        var rules = ruleRepo.findByTenantIdOrderByActCodeAscEffectiveFromDesc(tenantId);
        long unverified = rules.stream().filter(r -> !r.isVerified()).count();
        if (productionFiling && (rules.isEmpty() || unverified > 0)) {
            throw ApiException.badRequest("UNVERIFIED_STATUTORY_RULES",
                    "Production statutory filing blocked: verify official notifications and reviewer sign-off in Compliance Rules first.");
        }
        return Map.of(
                "status", productionFiling ? "READY_FOR_FILING" : "DRAFT_PREVIEW_ONLY",
                "period", year + "-" + String.format("%02d", month),
                "folders", List.of("PF", "ESIC", "PT", "LWF", "Salary", "Attendance", "BankPayment", "Invoice", "LabourCompliance", "Other"),
                "unverifiedRuleCount", unverified,
                "warning", unverified > 0 ? "Draft package contains unverified statutory rule configurations; do not file without review." : ""
        );
    }

    @GetMapping("/state-forms")
    public List<Map<String, Object>> stateForms() {
        return List.of(
                Map.of("jurisdiction", "MAHARASHTRA", "formCode", "FORM_B", "title", "Register of Wages", "status", "NEEDS_COMPLIANCE_REVIEW"),
                Map.of("jurisdiction", "MAHARASHTRA", "formCode", "FORM_T", "title", "Muster Roll / Combined Register", "status", "NEEDS_COMPLIANCE_REVIEW"),
                Map.of("jurisdiction", "CENTRAL", "formCode", "FORM_A", "title", "Employee Register", "status", "NEEDS_COMPLIANCE_REVIEW"),
                Map.of("jurisdiction", "CENTRAL", "formCode", "FORM_C", "title", "Register of Loan / Recoveries", "status", "NEEDS_COMPLIANCE_REVIEW"),
                Map.of("jurisdiction", "CENTRAL", "formCode", "FORM_D", "title", "Attendance Register", "status", "NEEDS_COMPLIANCE_REVIEW"),
                Map.of("jurisdiction", "DELHI", "formCode", "FORM_G", "title", "Register of Employment", "status", "NEEDS_COMPLIANCE_REVIEW"),
                Map.of("jurisdiction", "KARNATAKA", "formCode", "FORM_T", "title", "Combined Muster Roll cum Wages", "status", "NEEDS_COMPLIANCE_REVIEW"),
                Map.of("jurisdiction", "TAMIL_NADU", "formCode", "FORM_XV", "title", "Register of Wages", "status", "NEEDS_COMPLIANCE_REVIEW"),
                Map.of("jurisdiction", "GUJARAT", "formCode", "FORM_1", "title", "Muster Roll", "status", "NEEDS_COMPLIANCE_REVIEW"),
                Map.of("jurisdiction", "HARYANA", "formCode", "FORM_H", "title", "Wage Register", "status", "NEEDS_COMPLIANCE_REVIEW")
        );
    }
}
