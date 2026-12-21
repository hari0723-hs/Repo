package com.workpulse.payroll;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;
import java.util.UUID;

public final class PayrollEntities {
    private PayrollEntities() {}

    @Entity @Table(name = "payroll_runs", uniqueConstraints = @UniqueConstraint(columnNames = {"tenant_id", "run_code"}))
    public static class PayrollRun {
        @Id private UUID id = UUID.randomUUID();
        @Column(name = "tenant_id", nullable = false) private UUID tenantId;
        @Column(name = "company_id") private UUID companyId;
        @Column(name = "branch_id") private UUID branchId;
        @Column(name = "client_id") private UUID clientId;
        @Column(name = "contract_id") private UUID contractId;
        @Column(name = "run_code", nullable = false) private String runCode;
        @Column(name = "run_type", nullable = false) private String runType = "REGULAR";
        @Column(name = "period_year", nullable = false) private int periodYear;
        @Column(name = "period_month", nullable = false) private int periodMonth;
        @Column(name = "payment_date") private LocalDate paymentDate;
        @Column(name = "employee_count") private int employeeCount = 0;
        @Column(name = "total_gross", precision = 19, scale = 4) private BigDecimal totalGross = BigDecimal.ZERO;
        @Column(name = "total_deductions", precision = 19, scale = 4) private BigDecimal totalDeductions = BigDecimal.ZERO;
        @Column(name = "total_net", precision = 19, scale = 4) private BigDecimal totalNet = BigDecimal.ZERO;
        @Column(name = "total_ctc", precision = 19, scale = 4) private BigDecimal totalCtc = BigDecimal.ZERO;
        @Column(name = "total_billing", precision = 19, scale = 4) private BigDecimal totalBilling = BigDecimal.ZERO;
        @Column(name = "total_margin", precision = 19, scale = 4) private BigDecimal totalMargin = BigDecimal.ZERO;
        @Column(nullable = false) private String state = "DRAFT";
        @Column(name = "approval_status", nullable = false) private String approvalStatus = "DRAFT";
        @Column(name = "publication_status", nullable = false) private String publicationStatus = "UNPUBLISHED";
        @Column(name = "payment_status", nullable = false) private String paymentStatus = "UNPAID";
        private boolean locked = false;
        @Column(name = "reversed_from_run_id") private UUID reversedFromRunId;
        @Column(name = "preflight_json", columnDefinition = "TEXT") private String preflightJson = "[]";
        @Column(name = "created_by_user_id") private UUID createdByUserId;
        @Column(name = "approved_by_user_id") private UUID approvedByUserId;
        @Column(name = "approved_at") private Instant approvedAt;
        @Column(name = "published_at") private Instant publishedAt;
        private String remarks;
        @Column(name = "created_at", nullable = false) private Instant createdAt = Instant.now();
        @Version private Long version = 0L;

        public UUID getId() { return id; } public void setId(UUID id) { this.id = id; }
        public UUID getTenantId() { return tenantId; } public void setTenantId(UUID tenantId) { this.tenantId = tenantId; }
        public UUID getCompanyId() { return companyId; } public void setCompanyId(UUID companyId) { this.companyId = companyId; }
        public UUID getBranchId() { return branchId; } public void setBranchId(UUID branchId) { this.branchId = branchId; }
        public UUID getClientId() { return clientId; } public void setClientId(UUID clientId) { this.clientId = clientId; }
        public UUID getContractId() { return contractId; } public void setContractId(UUID contractId) { this.contractId = contractId; }
        public String getRunCode() { return runCode; } public void setRunCode(String runCode) { this.runCode = runCode; }
        public String getRunType() { return runType; } public void setRunType(String runType) { this.runType = runType; }
        public int getPeriodYear() { return periodYear; } public void setPeriodYear(int periodYear) { this.periodYear = periodYear; }
        public int getPeriodMonth() { return periodMonth; } public void setPeriodMonth(int periodMonth) { this.periodMonth = periodMonth; }
        public LocalDate getPaymentDate() { return paymentDate; } public void setPaymentDate(LocalDate paymentDate) { this.paymentDate = paymentDate; }
        public int getEmployeeCount() { return employeeCount; } public void setEmployeeCount(int employeeCount) { this.employeeCount = employeeCount; }
        public BigDecimal getTotalGross() { return totalGross; } public void setTotalGross(BigDecimal v) { this.totalGross = v; }
        public BigDecimal getTotalDeductions() { return totalDeductions; } public void setTotalDeductions(BigDecimal v) { this.totalDeductions = v; }
        public BigDecimal getTotalNet() { return totalNet; } public void setTotalNet(BigDecimal v) { this.totalNet = v; }
        public BigDecimal getTotalCtc() { return totalCtc; } public void setTotalCtc(BigDecimal v) { this.totalCtc = v; }
        public BigDecimal getTotalBilling() { return totalBilling; } public void setTotalBilling(BigDecimal v) { this.totalBilling = v; }
        public BigDecimal getTotalMargin() { return totalMargin; } public void setTotalMargin(BigDecimal v) { this.totalMargin = v; }
        public String getState() { return state; } public void setState(String state) { this.state = state; }
        public String getApprovalStatus() { return approvalStatus; } public void setApprovalStatus(String v) { this.approvalStatus = v; }
        public String getPublicationStatus() { return publicationStatus; } public void setPublicationStatus(String v) { this.publicationStatus = v; }
        public String getPaymentStatus() { return paymentStatus; } public void setPaymentStatus(String v) { this.paymentStatus = v; }
        public boolean isLocked() { return locked; } public void setLocked(boolean locked) { this.locked = locked; }
        public UUID getReversedFromRunId() { return reversedFromRunId; } public void setReversedFromRunId(UUID v) { this.reversedFromRunId = v; }
        public String getPreflightJson() { return preflightJson; } public void setPreflightJson(String v) { this.preflightJson = v; }
        public UUID getCreatedByUserId() { return createdByUserId; } public void setCreatedByUserId(UUID v) { this.createdByUserId = v; }
        public UUID getApprovedByUserId() { return approvedByUserId; } public void setApprovedByUserId(UUID v) { this.approvedByUserId = v; }
        public Instant getApprovedAt() { return approvedAt; } public void setApprovedAt(Instant v) { this.approvedAt = v; }
        public Instant getPublishedAt() { return publishedAt; } public void setPublishedAt(Instant v) { this.publishedAt = v; }
        public String getRemarks() { return remarks; } public void setRemarks(String remarks) { this.remarks = remarks; }
        public Instant getCreatedAt() { return createdAt; }
    }

    /**
     * Paysheet snapshot containing all 64 specified columns (plus billing/margin reconciliation).
     * Once locked, values are frozen and immutable against later master/contract revisions.
     */
    @Entity @Table(name = "paysheets", uniqueConstraints = @UniqueConstraint(columnNames = {"tenant_id", "payroll_run_id", "employee_id"}))
    public static class Paysheet {
        @Id private UUID id = UUID.randomUUID();
        @Column(name = "tenant_id", nullable = false) private UUID tenantId;
        @Column(name = "payroll_run_id", nullable = false) private UUID payrollRunId;
        @Column(name = "employee_id", nullable = false) private UUID employeeId;
        @Column(name = "client_id") private UUID clientId;
        @Column(name = "contract_id") private UUID contractId;
        @Column(name = "period_year", nullable = false) private int periodYear;
        @Column(name = "period_month", nullable = false) private int periodMonth;
        // 1-9 Identity
        @Column(name = "serial_no") private int serialNo;
        @Column(name = "employee_code", nullable = false) private String employeeCode;
        @Column(name = "employee_name", nullable = false) private String employeeName;
        @Column(name = "client_name") private String clientName;
        private String designation;
        private String department;
        private LocalDate doj;
        private String uan;
        @Column(name = "esic_number") private String esicNumber;
        // 10-18 Attendance
        @Column(name = "salary_days", precision = 10, scale = 4) private BigDecimal salaryDays = BigDecimal.valueOf(26);
        @Column(name = "present_days", precision = 10, scale = 4) private BigDecimal presentDays = BigDecimal.ZERO;
        @Column(name = "weekly_offs", precision = 10, scale = 4) private BigDecimal weeklyOffs = BigDecimal.ZERO;
        @Column(name = "paid_leave_days", precision = 10, scale = 4) private BigDecimal paidLeaveDays = BigDecimal.ZERO;
        @Column(precision = 10, scale = 4) private BigDecimal holidays = BigDecimal.ZERO;
        @Column(name = "absent_days", precision = 10, scale = 4) private BigDecimal absentDays = BigDecimal.ZERO;
        @Column(name = "lop_days", precision = 10, scale = 4) private BigDecimal lopDays = BigDecimal.ZERO;
        @Column(name = "paid_days", precision = 10, scale = 4) private BigDecimal paidDays = BigDecimal.ZERO;
        @Column(name = "ot_hours", precision = 10, scale = 4) private BigDecimal otHours = BigDecimal.ZERO;
        // 19-22 Fixed
        @Column(name = "fixed_basic", precision = 19, scale = 4) private BigDecimal fixedBasic = BigDecimal.ZERO;
        @Column(name = "fixed_da", precision = 19, scale = 4) private BigDecimal fixedDa = BigDecimal.ZERO;
        @Column(name = "fixed_hra", precision = 19, scale = 4) private BigDecimal fixedHra = BigDecimal.ZERO;
        @Column(name = "fixed_gross", precision = 19, scale = 4) private BigDecimal fixedGross = BigDecimal.ZERO;
        // 23-32 Earned
        @Column(name = "earned_basic", precision = 19, scale = 4) private BigDecimal earnedBasic = BigDecimal.ZERO;
        @Column(name = "earned_da", precision = 19, scale = 4) private BigDecimal earnedDa = BigDecimal.ZERO;
        @Column(name = "earned_hra", precision = 19, scale = 4) private BigDecimal earnedHra = BigDecimal.ZERO;
        @Column(name = "earned_allowances", precision = 19, scale = 4) private BigDecimal earnedAllowances = BigDecimal.ZERO;
        @Column(name = "ot_amount", precision = 19, scale = 4) private BigDecimal otAmount = BigDecimal.ZERO;
        @Column(precision = 19, scale = 4) private BigDecimal incentives = BigDecimal.ZERO;
        @Column(precision = 19, scale = 4) private BigDecimal bonus = BigDecimal.ZERO;
        @Column(precision = 19, scale = 4) private BigDecimal arrears = BigDecimal.ZERO;
        @Column(name = "other_additions", precision = 19, scale = 4) private BigDecimal otherAdditions = BigDecimal.ZERO;
        @Column(name = "gross_earnings", precision = 19, scale = 4) private BigDecimal grossEarnings = BigDecimal.ZERO;
        // 33-47 Statutory Wages & Deductions
        @Column(name = "pf_wages", precision = 19, scale = 4) private BigDecimal pfWages = BigDecimal.ZERO;
        @Column(name = "eps_wages", precision = 19, scale = 4) private BigDecimal epsWages = BigDecimal.ZERO;
        @Column(name = "edli_wages", precision = 19, scale = 4) private BigDecimal edliWages = BigDecimal.ZERO;
        @Column(name = "esic_wages", precision = 19, scale = 4) private BigDecimal esicWages = BigDecimal.ZERO;
        @Column(name = "employee_pf", precision = 19, scale = 4) private BigDecimal employeePf = BigDecimal.ZERO;
        @Column(precision = 19, scale = 4) private BigDecimal vpf = BigDecimal.ZERO;
        @Column(name = "employee_esic", precision = 19, scale = 4) private BigDecimal employeeEsic = BigDecimal.ZERO;
        @Column(precision = 19, scale = 4) private BigDecimal pt = BigDecimal.ZERO;
        @Column(precision = 19, scale = 4) private BigDecimal lwf = BigDecimal.ZERO;
        @Column(precision = 19, scale = 4) private BigDecimal tds = BigDecimal.ZERO;
        @Column(name = "advance_recovery", precision = 19, scale = 4) private BigDecimal advanceRecovery = BigDecimal.ZERO;
        @Column(name = "emi_recovery", precision = 19, scale = 4) private BigDecimal emiRecovery = BigDecimal.ZERO;
        @Column(name = "other_deductions", precision = 19, scale = 4) private BigDecimal otherDeductions = BigDecimal.ZERO;
        @Column(name = "total_deductions", precision = 19, scale = 4) private BigDecimal totalDeductions = BigDecimal.ZERO;
        @Column(name = "net_salary", precision = 19, scale = 4) private BigDecimal netSalary = BigDecimal.ZERO;
        // 48-58 Employer Costs & CTC
        @Column(name = "employer_epf", precision = 19, scale = 4) private BigDecimal employerEpf = BigDecimal.ZERO;
        @Column(name = "employer_eps", precision = 19, scale = 4) private BigDecimal employerEps = BigDecimal.ZERO;
        @Column(name = "employer_esic", precision = 19, scale = 4) private BigDecimal employerEsic = BigDecimal.ZERO;
        @Column(name = "edli_charge", precision = 19, scale = 4) private BigDecimal edliCharge = BigDecimal.ZERO;
        @Column(name = "admin_charges", precision = 19, scale = 4) private BigDecimal adminCharges = BigDecimal.ZERO;
        @Column(name = "employer_lwf", precision = 19, scale = 4) private BigDecimal employerLwf = BigDecimal.ZERO;
        @Column(name = "bonus_provision", precision = 19, scale = 4) private BigDecimal bonusProvision = BigDecimal.ZERO;
        @Column(name = "gratuity_provision", precision = 19, scale = 4) private BigDecimal gratuityProvision = BigDecimal.ZERO;
        @Column(name = "leave_provision", precision = 19, scale = 4) private BigDecimal leaveProvision = BigDecimal.ZERO;
        @Column(name = "additional_employer_cost", precision = 19, scale = 4) private BigDecimal additionalEmployerCost = BigDecimal.ZERO;
        @Column(name = "total_ctc", precision = 19, scale = 4) private BigDecimal totalCtc = BigDecimal.ZERO;
        // 59-64 Hold, Payable, Status + Separate Billing Reconciliation
        @Column(name = "salary_hold", precision = 19, scale = 4) private BigDecimal salaryHold = BigDecimal.ZERO;
        @Column(name = "payable_amount", precision = 19, scale = 4) private BigDecimal payableAmount = BigDecimal.ZERO;
        @Column(name = "paid_amount", precision = 19, scale = 4) private BigDecimal paidAmount = BigDecimal.ZERO;
        @Column(name = "billable_days", precision = 10, scale = 4) private BigDecimal billableDays = BigDecimal.ZERO;
        @Column(name = "billing_amount", precision = 19, scale = 4) private BigDecimal billingAmount = BigDecimal.ZERO;
        @Column(name = "direct_margin", precision = 19, scale = 4) private BigDecimal directMargin = BigDecimal.ZERO;
        @Column(name = "payment_status") private String paymentStatus = "UNPAID";
        @Column(name = "approval_status") private String approvalStatus = "DRAFT";
        private boolean published = false;
        private boolean locked = false;
        private String remarks;
        @Column(name = "calculation_trace_json", columnDefinition = "TEXT") private String calculationTraceJson = "{}";
        @Version private Long version = 0L;

        // Getters & Setters
        public UUID getId() { return id; } public void setId(UUID id) { this.id = id; }
        public UUID getTenantId() { return tenantId; } public void setTenantId(UUID v) { this.tenantId = v; }
        public UUID getPayrollRunId() { return payrollRunId; } public void setPayrollRunId(UUID v) { this.payrollRunId = v; }
        public UUID getEmployeeId() { return employeeId; } public void setEmployeeId(UUID v) { this.employeeId = v; }
        public UUID getClientId() { return clientId; } public void setClientId(UUID v) { this.clientId = v; }
        public UUID getContractId() { return contractId; } public void setContractId(UUID v) { this.contractId = v; }
        public int getPeriodYear() { return periodYear; } public void setPeriodYear(int v) { this.periodYear = v; }
        public int getPeriodMonth() { return periodMonth; } public void setPeriodMonth(int v) { this.periodMonth = v; }
        public int getSerialNo() { return serialNo; } public void setSerialNo(int v) { this.serialNo = v; }
        public String getEmployeeCode() { return employeeCode; } public void setEmployeeCode(String v) { this.employeeCode = v; }
        public String getEmployeeName() { return employeeName; } public void setEmployeeName(String v) { this.employeeName = v; }
        public String getClientName() { return clientName; } public void setClientName(String v) { this.clientName = v; }
        public String getDesignation() { return designation; } public void setDesignation(String v) { this.designation = v; }
        public String getDepartment() { return department; } public void setDepartment(String v) { this.department = v; }
        public LocalDate getDoj() { return doj; } public void setDoj(LocalDate v) { this.doj = v; }
        public String getUan() { return uan; } public void setUan(String v) { this.uan = v; }
        public String getEsicNumber() { return esicNumber; } public void setEsicNumber(String v) { this.esicNumber = v; }
        public BigDecimal getSalaryDays() { return salaryDays; } public void setSalaryDays(BigDecimal v) { this.salaryDays = v; }
        public BigDecimal getPresentDays() { return presentDays; } public void setPresentDays(BigDecimal v) { this.presentDays = v; }
        public BigDecimal getWeeklyOffs() { return weeklyOffs; } public void setWeeklyOffs(BigDecimal v) { this.weeklyOffs = v; }
        public BigDecimal getPaidLeaveDays() { return paidLeaveDays; } public void setPaidLeaveDays(BigDecimal v) { this.paidLeaveDays = v; }
        public BigDecimal getHolidays() { return holidays; } public void setHolidays(BigDecimal v) { this.holidays = v; }
        public BigDecimal getAbsentDays() { return absentDays; } public void setAbsentDays(BigDecimal v) { this.absentDays = v; }
        public BigDecimal getLopDays() { return lopDays; } public void setLopDays(BigDecimal v) { this.lopDays = v; }
        public BigDecimal getPaidDays() { return paidDays; } public void setPaidDays(BigDecimal v) { this.paidDays = v; }
        public BigDecimal getOtHours() { return otHours; } public void setOtHours(BigDecimal v) { this.otHours = v; }
        public BigDecimal getFixedBasic() { return fixedBasic; } public void setFixedBasic(BigDecimal v) { this.fixedBasic = v; }
        public BigDecimal getFixedDa() { return fixedDa; } public void setFixedDa(BigDecimal v) { this.fixedDa = v; }
        public BigDecimal getFixedHra() { return fixedHra; } public void setFixedHra(BigDecimal v) { this.fixedHra = v; }
        public BigDecimal getFixedGross() { return fixedGross; } public void setFixedGross(BigDecimal v) { this.fixedGross = v; }
        public BigDecimal getEarnedBasic() { return earnedBasic; } public void setEarnedBasic(BigDecimal v) { this.earnedBasic = v; }
        public BigDecimal getEarnedDa() { return earnedDa; } public void setEarnedDa(BigDecimal v) { this.earnedDa = v; }
        public BigDecimal getEarnedHra() { return earnedHra; } public void setEarnedHra(BigDecimal v) { this.earnedHra = v; }
        public BigDecimal getEarnedAllowances() { return earnedAllowances; } public void setEarnedAllowances(BigDecimal v) { this.earnedAllowances = v; }
        public BigDecimal getOtAmount() { return otAmount; } public void setOtAmount(BigDecimal v) { this.otAmount = v; }
        public BigDecimal getIncentives() { return incentives; } public void setIncentives(BigDecimal v) { this.incentives = v; }
        public BigDecimal getBonus() { return bonus; } public void setBonus(BigDecimal v) { this.bonus = v; }
        public BigDecimal getArrears() { return arrears; } public void setArrears(BigDecimal v) { this.arrears = v; }
        public BigDecimal getOtherAdditions() { return otherAdditions; } public void setOtherAdditions(BigDecimal v) { this.otherAdditions = v; }
        public BigDecimal getGrossEarnings() { return grossEarnings; } public void setGrossEarnings(BigDecimal v) { this.grossEarnings = v; }
        public BigDecimal getPfWages() { return pfWages; } public void setPfWages(BigDecimal v) { this.pfWages = v; }
        public BigDecimal getEpsWages() { return epsWages; } public void setEpsWages(BigDecimal v) { this.epsWages = v; }
        public BigDecimal getEdliWages() { return edliWages; } public void setEdliWages(BigDecimal v) { this.edliWages = v; }
        public BigDecimal getEsicWages() { return esicWages; } public void setEsicWages(BigDecimal v) { this.esicWages = v; }
        public BigDecimal getEmployeePf() { return employeePf; } public void setEmployeePf(BigDecimal v) { this.employeePf = v; }
        public BigDecimal getVpf() { return vpf; } public void setVpf(BigDecimal v) { this.vpf = v; }
        public BigDecimal getEmployeeEsic() { return employeeEsic; } public void setEmployeeEsic(BigDecimal v) { this.employeeEsic = v; }
        public BigDecimal getPt() { return pt; } public void setPt(BigDecimal v) { this.pt = v; }
        public BigDecimal getLwf() { return lwf; } public void setLwf(BigDecimal v) { this.lwf = v; }
        public BigDecimal getTds() { return tds; } public void setTds(BigDecimal v) { this.tds = v; }
        public BigDecimal getAdvanceRecovery() { return advanceRecovery; } public void setAdvanceRecovery(BigDecimal v) { this.advanceRecovery = v; }
        public BigDecimal getEmiRecovery() { return emiRecovery; } public void setEmiRecovery(BigDecimal v) { this.emiRecovery = v; }
        public BigDecimal getOtherDeductions() { return otherDeductions; } public void setOtherDeductions(BigDecimal v) { this.otherDeductions = v; }
        public BigDecimal getTotalDeductions() { return totalDeductions; } public void setTotalDeductions(BigDecimal v) { this.totalDeductions = v; }
        public BigDecimal getNetSalary() { return netSalary; } public void setNetSalary(BigDecimal v) { this.netSalary = v; }
        public BigDecimal getEmployerEpf() { return employerEpf; } public void setEmployerEpf(BigDecimal v) { this.employerEpf = v; }
        public BigDecimal getEmployerEps() { return employerEps; } public void setEmployerEps(BigDecimal v) { this.employerEps = v; }
        public BigDecimal getEmployerEsic() { return employerEsic; } public void setEmployerEsic(BigDecimal v) { this.employerEsic = v; }
        public BigDecimal getEdliCharge() { return edliCharge; } public void setEdliCharge(BigDecimal v) { this.edliCharge = v; }
        public BigDecimal getAdminCharges() { return adminCharges; } public void setAdminCharges(BigDecimal v) { this.adminCharges = v; }
        public BigDecimal getEmployerLwf() { return employerLwf; } public void setEmployerLwf(BigDecimal v) { this.employerLwf = v; }
        public BigDecimal getBonusProvision() { return bonusProvision; } public void setBonusProvision(BigDecimal v) { this.bonusProvision = v; }
        public BigDecimal getGratuityProvision() { return gratuityProvision; } public void setGratuityProvision(BigDecimal v) { this.gratuityProvision = v; }
        public BigDecimal getLeaveProvision() { return leaveProvision; } public void setLeaveProvision(BigDecimal v) { this.leaveProvision = v; }
        public BigDecimal getAdditionalEmployerCost() { return additionalEmployerCost; } public void setAdditionalEmployerCost(BigDecimal v) { this.additionalEmployerCost = v; }
        public BigDecimal getTotalCtc() { return totalCtc; } public void setTotalCtc(BigDecimal v) { this.totalCtc = v; }
        public BigDecimal getSalaryHold() { return salaryHold; } public void setSalaryHold(BigDecimal v) { this.salaryHold = v; }
        public BigDecimal getPayableAmount() { return payableAmount; } public void setPayableAmount(BigDecimal v) { this.payableAmount = v; }
        public BigDecimal getPaidAmount() { return paidAmount; } public void setPaidAmount(BigDecimal v) { this.paidAmount = v; }
        public BigDecimal getBillableDays() { return billableDays; } public void setBillableDays(BigDecimal v) { this.billableDays = v; }
        public BigDecimal getBillingAmount() { return billingAmount; } public void setBillingAmount(BigDecimal v) { this.billingAmount = v; }
        public BigDecimal getDirectMargin() { return directMargin; } public void setDirectMargin(BigDecimal v) { this.directMargin = v; }
        public String getPaymentStatus() { return paymentStatus; } public void setPaymentStatus(String v) { this.paymentStatus = v; }
        public String getApprovalStatus() { return approvalStatus; } public void setApprovalStatus(String v) { this.approvalStatus = v; }
        public boolean isPublished() { return published; } public void setPublished(boolean v) { this.published = v; }
        public boolean isLocked() { return locked; } public void setLocked(boolean v) { this.locked = v; }
        public String getRemarks() { return remarks; } public void setRemarks(String v) { this.remarks = v; }
        public String getCalculationTraceJson() { return calculationTraceJson; } public void setCalculationTraceJson(String v) { this.calculationTraceJson = v; }
    }

    @Entity @Table(name = "payment_batches")
    public static class PaymentBatch {
        @Id private UUID id = UUID.randomUUID();
        @Column(name = "tenant_id", nullable = false) private UUID tenantId;
        @Column(name = "payroll_run_id") private UUID payrollRunId;
        @Column(name = "batch_code", nullable = false) private String batchCode;
        @Column(name = "format_type") private String formatType = "GENERIC_CSV";
        @Column(name = "total_amount", precision = 19, scale = 4) private BigDecimal totalAmount = BigDecimal.ZERO;
        @Column(name = "record_count") private int recordCount = 0;
        @Column(name = "utr_reference") private String utrReference;
        @Column(nullable = false) private String status = "GENERATED"; // Generating a file NEVER marks salary paid!
        @Column(name = "confirmed_by") private String confirmedBy;
        @Column(name = "confirmed_at") private Instant confirmedAt;
        @Column(name = "created_at", nullable = false) private Instant createdAt = Instant.now();

        public UUID getId() { return id; } public void setId(UUID id) { this.id = id; }
        public UUID getTenantId() { return tenantId; } public void setTenantId(UUID v) { this.tenantId = v; }
        public UUID getPayrollRunId() { return payrollRunId; } public void setPayrollRunId(UUID v) { this.payrollRunId = v; }
        public String getBatchCode() { return batchCode; } public void setBatchCode(String v) { this.batchCode = v; }
        public String getFormatType() { return formatType; } public void setFormatType(String v) { this.formatType = v; }
        public BigDecimal getTotalAmount() { return totalAmount; } public void setTotalAmount(BigDecimal v) { this.totalAmount = v; }
        public int getRecordCount() { return recordCount; } public void setRecordCount(int v) { this.recordCount = v; }
        public String getUtrReference() { return utrReference; } public void setUtrReference(String v) { this.utrReference = v; }
        public String getStatus() { return status; } public void setStatus(String v) { this.status = v; }
        public String getConfirmedBy() { return confirmedBy; } public void setConfirmedBy(String v) { this.confirmedBy = v; }
        public Instant getConfirmedAt() { return confirmedAt; } public void setConfirmedAt(Instant v) { this.confirmedAt = v; }
    }
}
