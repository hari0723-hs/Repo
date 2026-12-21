package com.workpulse.contract;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;
import java.util.UUID;

public final class ContractEntities {
    private ContractEntities() {}

    @Entity @Table(name = "client_contracts", uniqueConstraints = @UniqueConstraint(columnNames = {"tenant_id", "contract_number"}))
    public static class ClientContract {
        @Id private UUID id = UUID.randomUUID();
        @Column(name = "tenant_id", nullable = false) private UUID tenantId;
        @Column(name = "company_id") private UUID companyId;
        @Column(name = "organization_id") private UUID organizationId;
        @Column(name = "client_id") private UUID clientId;
        @Column(name = "branch_id") private UUID branchId;
        @Column(name = "contract_number", nullable = false) private String contractNumber;
        @Column(nullable = false) private String title;
        @Column(name = "contract_type") private String contractType = "MANPOWER";
        @Column(name = "agreement_ref") private String agreementRef;
        @Column(name = "work_order_ref") private String workOrderRef;
        @Column(name = "po_ref") private String poRef;
        @Column(name = "start_date", nullable = false) private LocalDate startDate;
        @Column(name = "end_date") private LocalDate endDate;
        private String currency = "INR";
        @Column(name = "contract_value", precision = 19, scale = 4) private BigDecimal contractValue = BigDecimal.ZERO;
        @Column(name = "salary_basis") private String salaryBasis = "FIXED_26";
        @Column(name = "divisor_days", precision = 10, scale = 4) private BigDecimal divisorDays = BigDecimal.valueOf(26);
        @Column(name = "pf_applicable", nullable = false) private boolean pfApplicable = false;
        @Column(name = "pf_ceiling", precision = 19, scale = 4) private BigDecimal pfCeiling = BigDecimal.valueOf(15000);
        @Column(name = "esic_applicable", nullable = false) private boolean esicApplicable = false;
        @Column(name = "esic_ceiling", precision = 19, scale = 4) private BigDecimal esicCeiling = BigDecimal.valueOf(21000);
        @Column(name = "pt_applicable", nullable = false) private boolean ptApplicable = false;
        @Column(name = "lwf_applicable", nullable = false) private boolean lwfApplicable = false;
        @Column(name = "ot_allowed", nullable = false) private boolean otAllowed = true;
        @Column(name = "ot_pay_rate", precision = 19, scale = 4) private BigDecimal otPayRate = BigDecimal.ZERO;
        @Column(name = "ot_bill_rate", precision = 19, scale = 4) private BigDecimal otBillRate = BigDecimal.ZERO;
        @Column(name = "billing_mode") private String billingMode = "ATTENDANCE";
        @Column(name = "service_charge_type") private String serviceChargeType = "PERCENT";
        @Column(name = "service_charge_value", precision = 19, scale = 4) private BigDecimal serviceChargeValue = BigDecimal.ZERO;
        @Column(name = "service_charge_base") private String serviceChargeBase = "GROSS";
        @Column(name = "emd_amount", precision = 19, scale = 4) private BigDecimal emdAmount = BigDecimal.ZERO;
        @Column(name = "security_deposit", precision = 19, scale = 4) private BigDecimal securityDeposit = BigDecimal.ZERO;
        @Column(name = "credit_days") private Integer creditDays = 30;
        @Column(name = "tabs_config_json", columnDefinition = "TEXT") private String tabsConfigJson = "{}";
        @Column(name = "manager_name") private String managerName;
        @Column(columnDefinition = "TEXT") private String notes;
        @Column(name = "current_version_no") private int currentVersionNo = 1;
        @Column(nullable = false) private String status = "ACTIVE";
        @Column(name = "created_at", nullable = false) private Instant createdAt = Instant.now();
        @Version private Long version = 0L;

        public UUID getId() { return id; } public void setId(UUID id) { this.id = id; }
        public UUID getTenantId() { return tenantId; } public void setTenantId(UUID tenantId) { this.tenantId = tenantId; }
        public UUID getCompanyId() { return companyId; } public void setCompanyId(UUID companyId) { this.companyId = companyId; }
        public UUID getOrganizationId() { return organizationId; } public void setOrganizationId(UUID organizationId) { this.organizationId = organizationId; }
        public UUID getClientId() { return clientId; } public void setClientId(UUID clientId) { this.clientId = clientId; }
        public UUID getBranchId() { return branchId; } public void setBranchId(UUID branchId) { this.branchId = branchId; }
        public String getContractNumber() { return contractNumber; } public void setContractNumber(String contractNumber) { this.contractNumber = contractNumber; }
        public String getTitle() { return title; } public void setTitle(String title) { this.title = title; }
        public String getContractType() { return contractType; } public void setContractType(String contractType) { this.contractType = contractType; }
        public String getAgreementRef() { return agreementRef; } public void setAgreementRef(String agreementRef) { this.agreementRef = agreementRef; }
        public String getWorkOrderRef() { return workOrderRef; } public void setWorkOrderRef(String workOrderRef) { this.workOrderRef = workOrderRef; }
        public String getPoRef() { return poRef; } public void setPoRef(String poRef) { this.poRef = poRef; }
        public LocalDate getStartDate() { return startDate; } public void setStartDate(LocalDate startDate) { this.startDate = startDate; }
        public LocalDate getEndDate() { return endDate; } public void setEndDate(LocalDate endDate) { this.endDate = endDate; }
        public String getCurrency() { return currency; } public void setCurrency(String currency) { this.currency = currency; }
        public BigDecimal getContractValue() { return contractValue; } public void setContractValue(BigDecimal contractValue) { this.contractValue = contractValue; }
        public String getSalaryBasis() { return salaryBasis; } public void setSalaryBasis(String salaryBasis) { this.salaryBasis = salaryBasis; }
        public BigDecimal getDivisorDays() { return divisorDays; } public void setDivisorDays(BigDecimal divisorDays) { this.divisorDays = divisorDays; }
        public boolean isPfApplicable() { return pfApplicable; } public void setPfApplicable(boolean pfApplicable) { this.pfApplicable = pfApplicable; }
        public BigDecimal getPfCeiling() { return pfCeiling; } public void setPfCeiling(BigDecimal pfCeiling) { this.pfCeiling = pfCeiling; }
        public boolean isEsicApplicable() { return esicApplicable; } public void setEsicApplicable(boolean esicApplicable) { this.esicApplicable = esicApplicable; }
        public BigDecimal getEsicCeiling() { return esicCeiling; } public void setEsicCeiling(BigDecimal esicCeiling) { this.esicCeiling = esicCeiling; }
        public boolean isPtApplicable() { return ptApplicable; } public void setPtApplicable(boolean ptApplicable) { this.ptApplicable = ptApplicable; }
        public boolean isLwfApplicable() { return lwfApplicable; } public void setLwfApplicable(boolean lwfApplicable) { this.lwfApplicable = lwfApplicable; }
        public boolean isOtAllowed() { return otAllowed; } public void setOtAllowed(boolean otAllowed) { this.otAllowed = otAllowed; }
        public BigDecimal getOtPayRate() { return otPayRate; } public void setOtPayRate(BigDecimal otPayRate) { this.otPayRate = otPayRate; }
        public BigDecimal getOtBillRate() { return otBillRate; } public void setOtBillRate(BigDecimal otBillRate) { this.otBillRate = otBillRate; }
        public String getBillingMode() { return billingMode; } public void setBillingMode(String billingMode) { this.billingMode = billingMode; }
        public String getServiceChargeType() { return serviceChargeType; } public void setServiceChargeType(String serviceChargeType) { this.serviceChargeType = serviceChargeType; }
        public BigDecimal getServiceChargeValue() { return serviceChargeValue; } public void setServiceChargeValue(BigDecimal serviceChargeValue) { this.serviceChargeValue = serviceChargeValue; }
        public String getServiceChargeBase() { return serviceChargeBase; } public void setServiceChargeBase(String serviceChargeBase) { this.serviceChargeBase = serviceChargeBase; }
        public BigDecimal getEmdAmount() { return emdAmount; } public void setEmdAmount(BigDecimal emdAmount) { this.emdAmount = emdAmount; }
        public BigDecimal getSecurityDeposit() { return securityDeposit; } public void setSecurityDeposit(BigDecimal securityDeposit) { this.securityDeposit = securityDeposit; }
        public Integer getCreditDays() { return creditDays; } public void setCreditDays(Integer creditDays) { this.creditDays = creditDays; }
        public String getTabsConfigJson() { return tabsConfigJson; } public void setTabsConfigJson(String tabsConfigJson) { this.tabsConfigJson = tabsConfigJson; }
        public String getManagerName() { return managerName; } public void setManagerName(String managerName) { this.managerName = managerName; }
        public String getNotes() { return notes; } public void setNotes(String notes) { this.notes = notes; }
        public int getCurrentVersionNo() { return currentVersionNo; } public void setCurrentVersionNo(int currentVersionNo) { this.currentVersionNo = currentVersionNo; }
        public String getStatus() { return status; } public void setStatus(String status) { this.status = status; }
    }

    @Entity @Table(name = "contract_resources")
    public static class ContractResource {
        @Id private UUID id = UUID.randomUUID();
        @Column(name = "tenant_id", nullable = false) private UUID tenantId;
        @Column(name = "contract_id", nullable = false) private UUID contractId;
        @Column(nullable = false) private String code;
        @Column(nullable = false) private String designation;
        private String department;
        @Column(name = "skill_level") private String skillLevel = "SKILLED";
        @Column(name = "employment_class") private String employmentClass = "SKILLED";
        @Column(name = "sanctioned_count") private int sanctionedCount = 1;
        @Column(name = "deployed_count") private int deployedCount = 0;
        @Column(name = "duty_hours", precision = 8, scale = 2) private BigDecimal dutyHours = BigDecimal.valueOf(8);
        @Column(name = "working_days", precision = 8, scale = 2) private BigDecimal workingDays = BigDecimal.valueOf(26);
        @Column(name = "salary_basis") private String salaryBasis = "FIXED_26";
        @Column(name = "monthly_gross", precision = 19, scale = 4) private BigDecimal monthlyGross = BigDecimal.ZERO;
        @Column(name = "monthly_ctc", precision = 19, scale = 4) private BigDecimal monthlyCtc = BigDecimal.ZERO;
        @Column(name = "monthly_billing_rate", precision = 19, scale = 4) private BigDecimal monthlyBillingRate = BigDecimal.ZERO;
        @Column(name = "ot_pay_rate", precision = 19, scale = 4) private BigDecimal otPayRate = BigDecimal.ZERO;
        @Column(name = "ot_bill_rate", precision = 19, scale = 4) private BigDecimal otBillRate = BigDecimal.ZERO;
        @Column(name = "extra_employer_cost", precision = 19, scale = 4) private BigDecimal extraEmployerCost = BigDecimal.ZERO;
        @Column(name = "service_fee", precision = 19, scale = 4) private BigDecimal serviceFee = BigDecimal.ZERO;
        @Column(name = "effective_from", nullable = false) private LocalDate effectiveFrom;
        @Column(name = "effective_to") private LocalDate effectiveTo;
        @Column(nullable = false) private String status = "ACTIVE";
        @Version private Long version = 0L;

        public UUID getId() { return id; } public void setId(UUID id) { this.id = id; }
        public UUID getTenantId() { return tenantId; } public void setTenantId(UUID tenantId) { this.tenantId = tenantId; }
        public UUID getContractId() { return contractId; } public void setContractId(UUID contractId) { this.contractId = contractId; }
        public String getCode() { return code; } public void setCode(String code) { this.code = code; }
        public String getDesignation() { return designation; } public void setDesignation(String designation) { this.designation = designation; }
        public String getDepartment() { return department; } public void setDepartment(String department) { this.department = department; }
        public String getSkillLevel() { return skillLevel; } public void setSkillLevel(String skillLevel) { this.skillLevel = skillLevel; }
        public String getEmploymentClass() { return employmentClass; } public void setEmploymentClass(String employmentClass) { this.employmentClass = employmentClass; }
        public int getSanctionedCount() { return sanctionedCount; } public void setSanctionedCount(int sanctionedCount) { this.sanctionedCount = sanctionedCount; }
        public int getDeployedCount() { return deployedCount; } public void setDeployedCount(int deployedCount) { this.deployedCount = deployedCount; }
        public BigDecimal getDutyHours() { return dutyHours; } public void setDutyHours(BigDecimal dutyHours) { this.dutyHours = dutyHours; }
        public BigDecimal getWorkingDays() { return workingDays; } public void setWorkingDays(BigDecimal workingDays) { this.workingDays = workingDays; }
        public String getSalaryBasis() { return salaryBasis; } public void setSalaryBasis(String salaryBasis) { this.salaryBasis = salaryBasis; }
        public BigDecimal getMonthlyGross() { return monthlyGross; } public void setMonthlyGross(BigDecimal monthlyGross) { this.monthlyGross = monthlyGross; }
        public BigDecimal getMonthlyCtc() { return monthlyCtc; } public void setMonthlyCtc(BigDecimal monthlyCtc) { this.monthlyCtc = monthlyCtc; }
        public BigDecimal getMonthlyBillingRate() { return monthlyBillingRate; } public void setMonthlyBillingRate(BigDecimal monthlyBillingRate) { this.monthlyBillingRate = monthlyBillingRate; }
        public BigDecimal getOtPayRate() { return otPayRate; } public void setOtPayRate(BigDecimal otPayRate) { this.otPayRate = otPayRate; }
        public BigDecimal getOtBillRate() { return otBillRate; } public void setOtBillRate(BigDecimal otBillRate) { this.otBillRate = otBillRate; }
        public BigDecimal getExtraEmployerCost() { return extraEmployerCost; } public void setExtraEmployerCost(BigDecimal extraEmployerCost) { this.extraEmployerCost = extraEmployerCost; }
        public BigDecimal getServiceFee() { return serviceFee; } public void setServiceFee(BigDecimal serviceFee) { this.serviceFee = serviceFee; }
        public LocalDate getEffectiveFrom() { return effectiveFrom; } public void setEffectiveFrom(LocalDate effectiveFrom) { this.effectiveFrom = effectiveFrom; }
        public LocalDate getEffectiveTo() { return effectiveTo; } public void setEffectiveTo(LocalDate effectiveTo) { this.effectiveTo = effectiveTo; }
        public String getStatus() { return status; } public void setStatus(String status) { this.status = status; }
    }

    @Entity @Table(name = "contract_revisions")
    public static class ContractRevision {
        @Id private UUID id = UUID.randomUUID();
        @Column(name = "tenant_id", nullable = false) private UUID tenantId;
        @Column(name = "contract_id", nullable = false) private UUID contractId;
        @Column(name = "version_no", nullable = false) private int versionNo;
        @Column(name = "effective_from", nullable = false) private LocalDate effectiveFrom;
        @Column(name = "previous_monthly_gross", precision = 19, scale = 4) private BigDecimal previousMonthlyGross = BigDecimal.ZERO;
        @Column(name = "new_monthly_gross", precision = 19, scale = 4) private BigDecimal newMonthlyGross = BigDecimal.ZERO;
        @Column(name = "previous_billing_rate", precision = 19, scale = 4) private BigDecimal previousBillingRate = BigDecimal.ZERO;
        @Column(name = "new_billing_rate", precision = 19, scale = 4) private BigDecimal newBillingRate = BigDecimal.ZERO;
        private String reason;
        @Column(name = "created_by_name") private String createdByName;
        @Column(name = "approved_by_name") private String approvedByName;
        @Column(name = "approved_at") private Instant approvedAt = Instant.now();
        private String status = "APPROVED";
        @Column(name = "created_at", nullable = false) private Instant createdAt = Instant.now();

        public UUID getId() { return id; } public void setId(UUID id) { this.id = id; }
        public UUID getTenantId() { return tenantId; } public void setTenantId(UUID tenantId) { this.tenantId = tenantId; }
        public UUID getContractId() { return contractId; } public void setContractId(UUID contractId) { this.contractId = contractId; }
        public int getVersionNo() { return versionNo; } public void setVersionNo(int versionNo) { this.versionNo = versionNo; }
        public LocalDate getEffectiveFrom() { return effectiveFrom; } public void setEffectiveFrom(LocalDate effectiveFrom) { this.effectiveFrom = effectiveFrom; }
        public BigDecimal getPreviousMonthlyGross() { return previousMonthlyGross; } public void setPreviousMonthlyGross(BigDecimal v) { this.previousMonthlyGross = v; }
        public BigDecimal getNewMonthlyGross() { return newMonthlyGross; } public void setNewMonthlyGross(BigDecimal v) { this.newMonthlyGross = v; }
        public BigDecimal getPreviousBillingRate() { return previousBillingRate; } public void setPreviousBillingRate(BigDecimal v) { this.previousBillingRate = v; }
        public BigDecimal getNewBillingRate() { return newBillingRate; } public void setNewBillingRate(BigDecimal v) { this.newBillingRate = v; }
        public String getReason() { return reason; } public void setReason(String reason) { this.reason = reason; }
        public String getCreatedByName() { return createdByName; } public void setCreatedByName(String createdByName) { this.createdByName = createdByName; }
        public String getApprovedByName() { return approvedByName; } public void setApprovedByName(String approvedByName) { this.approvedByName = approvedByName; }
        public String getStatus() { return status; } public void setStatus(String status) { this.status = status; }
    }
}
