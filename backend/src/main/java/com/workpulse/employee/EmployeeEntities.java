package com.workpulse.employee;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;
import java.util.UUID;

public final class EmployeeEntities {
    private EmployeeEntities() {}

    @Entity @Table(name = "candidates", uniqueConstraints = @UniqueConstraint(columnNames = {"tenant_id", "candidate_code"}))
    public static class Candidate {
        @Id private UUID id = UUID.randomUUID();
        @Column(name = "tenant_id", nullable = false) private UUID tenantId;
        @Column(name = "branch_id") private UUID branchId;
        @Column(name = "client_id") private UUID clientId;
        @Column(name = "candidate_code", nullable = false) private String candidateCode;
        @Column(name = "full_name", nullable = false) private String fullName;
        private String phone;
        private String email;
        private String gender;
        private LocalDate dob;
        @Column(name = "enquiry_date") private LocalDate enquiryDate;
        @Column(name = "position_applied") private String positionApplied;
        private String source;
        @Column(name = "aadhaar_kyc_status") private String aadhaarKycStatus = "PENDING";
        @Column(name = "bank_verify_status") private String bankVerifyStatus = "PENDING";
        @Column(name = "offer_status") private String offerStatus = "NEW";
        @Column(name = "converted_employee_id") private UUID convertedEmployeeId;
        @Column(nullable = false) private String status = "APPLICANT";
        @Column(name = "created_at", nullable = false) private Instant createdAt = Instant.now();
        @Version private Long version = 0L;

        public UUID getId() { return id; } public void setId(UUID id) { this.id = id; }
        public UUID getTenantId() { return tenantId; } public void setTenantId(UUID tenantId) { this.tenantId = tenantId; }
        public UUID getBranchId() { return branchId; } public void setBranchId(UUID branchId) { this.branchId = branchId; }
        public UUID getClientId() { return clientId; } public void setClientId(UUID clientId) { this.clientId = clientId; }
        public String getCandidateCode() { return candidateCode; } public void setCandidateCode(String candidateCode) { this.candidateCode = candidateCode; }
        public String getFullName() { return fullName; } public void setFullName(String fullName) { this.fullName = fullName; }
        public String getPhone() { return phone; } public void setPhone(String phone) { this.phone = phone; }
        public String getEmail() { return email; } public void setEmail(String email) { this.email = email; }
        public String getGender() { return gender; } public void setGender(String gender) { this.gender = gender; }
        public LocalDate getDob() { return dob; } public void setDob(LocalDate dob) { this.dob = dob; }
        public LocalDate getEnquiryDate() { return enquiryDate; } public void setEnquiryDate(LocalDate enquiryDate) { this.enquiryDate = enquiryDate; }
        public String getPositionApplied() { return positionApplied; } public void setPositionApplied(String positionApplied) { this.positionApplied = positionApplied; }
        public String getSource() { return source; } public void setSource(String source) { this.source = source; }
        public String getAadhaarKycStatus() { return aadhaarKycStatus; } public void setAadhaarKycStatus(String v) { this.aadhaarKycStatus = v; }
        public String getBankVerifyStatus() { return bankVerifyStatus; } public void setBankVerifyStatus(String v) { this.bankVerifyStatus = v; }
        public String getOfferStatus() { return offerStatus; } public void setOfferStatus(String offerStatus) { this.offerStatus = offerStatus; }
        public UUID getConvertedEmployeeId() { return convertedEmployeeId; } public void setConvertedEmployeeId(UUID v) { this.convertedEmployeeId = v; }
        public String getStatus() { return status; } public void setStatus(String status) { this.status = status; }
    }

    @Entity @Table(name = "employees", uniqueConstraints = @UniqueConstraint(columnNames = {"tenant_id", "employee_code"}))
    public static class Employee {
        @Id private UUID id = UUID.randomUUID();
        @Column(name = "tenant_id", nullable = false) private UUID tenantId;
        @Column(name = "company_id") private UUID companyId;
        @Column(name = "branch_id") private UUID branchId;
        @Column(name = "organization_id") private UUID organizationId;
        @Column(name = "client_id") private UUID clientId;
        @Column(name = "contract_id") private UUID contractId;
        @Column(name = "resource_id") private UUID resourceId;
        @Column(name = "employee_code", nullable = false) private String employeeCode;
        private String salutation;
        @Column(name = "first_name", nullable = false) private String firstName;
        @Column(name = "middle_name") private String middleName;
        @Column(name = "last_name") private String lastName;
        @Column(name = "full_name", nullable = false) private String fullName;
        @Column(name = "father_name") private String fatherName;
        private String gender;
        private LocalDate dob;
        @Column(name = "blood_group") private String bloodGroup;
        private String phone;
        private String email;
        private String department;
        private String designation;
        @Column(name = "employee_category") private String employeeCategory;
        @Column(name = "employment_type") private String employmentType = "FULL_TIME";
        @Column(nullable = false) private LocalDate doj;
        @Column(name = "exit_date") private LocalDate exitDate;
        @Column(name = "weekly_off") private String weeklyOff = "SUNDAY";
        @Column(name = "shift_code") private String shiftCode = "GENERAL";
        @Column(name = "internal_only", nullable = false) private boolean internalOnly = false;
        private String state;
        @Column(name = "pan_masked") private String panMasked;
        @Column(name = "aadhaar_masked") private String aadhaarMasked;
        private String uan;
        @Column(name = "pf_applicable", nullable = false) private boolean pfApplicable = false;
        @Column(name = "esic_number") private String esicNumber;
        @Column(name = "esic_applicable", nullable = false) private boolean esicApplicable = false;
        @Column(name = "pt_applicable", nullable = false) private boolean ptApplicable = false;
        @Column(name = "lwf_applicable", nullable = false) private boolean lwfApplicable = false;
        @Column(name = "bank_name") private String bankName;
        @Column(name = "bank_account_masked") private String bankAccountMasked;
        @Column(name = "bank_ifsc") private String bankIfsc;
        @Column(name = "bank_verified", nullable = false) private boolean bankVerified = false;
        @Column(name = "kyc_verified", nullable = false) private boolean kycVerified = false;
        @Column(name = "police_verified", nullable = false) private boolean policeVerified = false;
        @Column(name = "face_enrolled", nullable = false) private boolean faceEnrolled = false;
        @Column(name = "monthly_gross", precision = 19, scale = 4) private BigDecimal monthlyGross = BigDecimal.ZERO;
        @Column(name = "monthly_basic", precision = 19, scale = 4) private BigDecimal monthlyBasic = BigDecimal.ZERO;
        @Column(name = "monthly_da", precision = 19, scale = 4) private BigDecimal monthlyDa = BigDecimal.ZERO;
        @Column(name = "monthly_hra", precision = 19, scale = 4) private BigDecimal monthlyHra = BigDecimal.ZERO;
        @Column(name = "monthly_allowances", precision = 19, scale = 4) private BigDecimal monthlyAllowances = BigDecimal.ZERO;
        @Column(name = "monthly_ctc", precision = 19, scale = 4) private BigDecimal monthlyCtc = BigDecimal.ZERO;
        @Column(name = "monthly_billing_rate", precision = 19, scale = 4) private BigDecimal monthlyBillingRate = BigDecimal.ZERO;
        @Column(name = "extra_employer_cost", precision = 19, scale = 4) private BigDecimal extraEmployerCost = BigDecimal.ZERO;
        @Column(name = "ot_pay_rate", precision = 19, scale = 4) private BigDecimal otPayRate = BigDecimal.ZERO;
        @Column(name = "ot_bill_rate", precision = 19, scale = 4) private BigDecimal otBillRate = BigDecimal.ZERO;
        @Column(name = "salary_divisor", precision = 10, scale = 4) private BigDecimal salaryDivisor = BigDecimal.valueOf(26);
        @Column(name = "profile_tabs_json", columnDefinition = "TEXT") private String profileTabsJson = "{}";
        @Column(nullable = false) private String status = "ACTIVE";
        @Column(name = "created_by_name") private String createdByName;
        @Column(name = "created_at", nullable = false) private Instant createdAt = Instant.now();
        @Version private Long version = 0L;

        public UUID getId() { return id; } public void setId(UUID id) { this.id = id; }
        public UUID getTenantId() { return tenantId; } public void setTenantId(UUID tenantId) { this.tenantId = tenantId; }
        public UUID getCompanyId() { return companyId; } public void setCompanyId(UUID companyId) { this.companyId = companyId; }
        public UUID getBranchId() { return branchId; } public void setBranchId(UUID branchId) { this.branchId = branchId; }
        public UUID getOrganizationId() { return organizationId; } public void setOrganizationId(UUID organizationId) { this.organizationId = organizationId; }
        public UUID getClientId() { return clientId; } public void setClientId(UUID clientId) { this.clientId = clientId; }
        public UUID getContractId() { return contractId; } public void setContractId(UUID contractId) { this.contractId = contractId; }
        public UUID getResourceId() { return resourceId; } public void setResourceId(UUID resourceId) { this.resourceId = resourceId; }
        public String getEmployeeCode() { return employeeCode; } public void setEmployeeCode(String employeeCode) { this.employeeCode = employeeCode; }
        public String getSalutation() { return salutation; } public void setSalutation(String salutation) { this.salutation = salutation; }
        public String getFirstName() { return firstName; } public void setFirstName(String firstName) { this.firstName = firstName; }
        public String getMiddleName() { return middleName; } public void setMiddleName(String middleName) { this.middleName = middleName; }
        public String getLastName() { return lastName; } public void setLastName(String lastName) { this.lastName = lastName; }
        public String getFullName() { return fullName; } public void setFullName(String fullName) { this.fullName = fullName; }
        public String getFatherName() { return fatherName; } public void setFatherName(String fatherName) { this.fatherName = fatherName; }
        public String getGender() { return gender; } public void setGender(String gender) { this.gender = gender; }
        public LocalDate getDob() { return dob; } public void setDob(LocalDate dob) { this.dob = dob; }
        public String getBloodGroup() { return bloodGroup; } public void setBloodGroup(String bloodGroup) { this.bloodGroup = bloodGroup; }
        public String getPhone() { return phone; } public void setPhone(String phone) { this.phone = phone; }
        public String getEmail() { return email; } public void setEmail(String email) { this.email = email; }
        public String getDepartment() { return department; } public void setDepartment(String department) { this.department = department; }
        public String getDesignation() { return designation; } public void setDesignation(String designation) { this.designation = designation; }
        public String getEmployeeCategory() { return employeeCategory; } public void setEmployeeCategory(String employeeCategory) { this.employeeCategory = employeeCategory; }
        public String getEmploymentType() { return employmentType; } public void setEmploymentType(String employmentType) { this.employmentType = employmentType; }
        public LocalDate getDoj() { return doj; } public void setDoj(LocalDate doj) { this.doj = doj; }
        public LocalDate getExitDate() { return exitDate; } public void setExitDate(LocalDate exitDate) { this.exitDate = exitDate; }
        public String getWeeklyOff() { return weeklyOff; } public void setWeeklyOff(String weeklyOff) { this.weeklyOff = weeklyOff; }
        public String getShiftCode() { return shiftCode; } public void setShiftCode(String shiftCode) { this.shiftCode = shiftCode; }
        public boolean isInternalOnly() { return internalOnly; } public void setInternalOnly(boolean internalOnly) { this.internalOnly = internalOnly; }
        public String getState() { return state; } public void setState(String state) { this.state = state; }
        public String getPanMasked() { return panMasked; } public void setPanMasked(String panMasked) { this.panMasked = panMasked; }
        public String getAadhaarMasked() { return aadhaarMasked; } public void setAadhaarMasked(String aadhaarMasked) { this.aadhaarMasked = aadhaarMasked; }
        public String getUan() { return uan; } public void setUan(String uan) { this.uan = uan; }
        public boolean isPfApplicable() { return pfApplicable; } public void setPfApplicable(boolean pfApplicable) { this.pfApplicable = pfApplicable; }
        public String getEsicNumber() { return esicNumber; } public void setEsicNumber(String esicNumber) { this.esicNumber = esicNumber; }
        public boolean isEsicApplicable() { return esicApplicable; } public void setEsicApplicable(boolean esicApplicable) { this.esicApplicable = esicApplicable; }
        public boolean isPtApplicable() { return ptApplicable; } public void setPtApplicable(boolean ptApplicable) { this.ptApplicable = ptApplicable; }
        public boolean isLwfApplicable() { return lwfApplicable; } public void setLwfApplicable(boolean lwfApplicable) { this.lwfApplicable = lwfApplicable; }
        public String getBankName() { return bankName; } public void setBankName(String bankName) { this.bankName = bankName; }
        public String getBankAccountMasked() { return bankAccountMasked; } public void setBankAccountMasked(String bankAccountMasked) { this.bankAccountMasked = bankAccountMasked; }
        public String getBankIfsc() { return bankIfsc; } public void setBankIfsc(String bankIfsc) { this.bankIfsc = bankIfsc; }
        public boolean isBankVerified() { return bankVerified; } public void setBankVerified(boolean bankVerified) { this.bankVerified = bankVerified; }
        public boolean isKycVerified() { return kycVerified; } public void setKycVerified(boolean kycVerified) { this.kycVerified = kycVerified; }
        public boolean isPoliceVerified() { return policeVerified; } public void setPoliceVerified(boolean policeVerified) { this.policeVerified = policeVerified; }
        public boolean isFaceEnrolled() { return faceEnrolled; } public void setFaceEnrolled(boolean faceEnrolled) { this.faceEnrolled = faceEnrolled; }
        public BigDecimal getMonthlyGross() { return monthlyGross; } public void setMonthlyGross(BigDecimal monthlyGross) { this.monthlyGross = monthlyGross; }
        public BigDecimal getMonthlyBasic() { return monthlyBasic; } public void setMonthlyBasic(BigDecimal monthlyBasic) { this.monthlyBasic = monthlyBasic; }
        public BigDecimal getMonthlyDa() { return monthlyDa; } public void setMonthlyDa(BigDecimal monthlyDa) { this.monthlyDa = monthlyDa; }
        public BigDecimal getMonthlyHra() { return monthlyHra; } public void setMonthlyHra(BigDecimal monthlyHra) { this.monthlyHra = monthlyHra; }
        public BigDecimal getMonthlyAllowances() { return monthlyAllowances; } public void setMonthlyAllowances(BigDecimal monthlyAllowances) { this.monthlyAllowances = monthlyAllowances; }
        public BigDecimal getMonthlyCtc() { return monthlyCtc; } public void setMonthlyCtc(BigDecimal monthlyCtc) { this.monthlyCtc = monthlyCtc; }
        public BigDecimal getMonthlyBillingRate() { return monthlyBillingRate; } public void setMonthlyBillingRate(BigDecimal monthlyBillingRate) { this.monthlyBillingRate = monthlyBillingRate; }
        public BigDecimal getExtraEmployerCost() { return extraEmployerCost; } public void setExtraEmployerCost(BigDecimal extraEmployerCost) { this.extraEmployerCost = extraEmployerCost; }
        public BigDecimal getOtPayRate() { return otPayRate; } public void setOtPayRate(BigDecimal otPayRate) { this.otPayRate = otPayRate; }
        public BigDecimal getOtBillRate() { return otBillRate; } public void setOtBillRate(BigDecimal otBillRate) { this.otBillRate = otBillRate; }
        public BigDecimal getSalaryDivisor() { return salaryDivisor; } public void setSalaryDivisor(BigDecimal salaryDivisor) { this.salaryDivisor = salaryDivisor; }
        public String getProfileTabsJson() { return profileTabsJson; } public void setProfileTabsJson(String profileTabsJson) { this.profileTabsJson = profileTabsJson; }
        public String getStatus() { return status; } public void setStatus(String status) { this.status = status; }
        public String getCreatedByName() { return createdByName; } public void setCreatedByName(String createdByName) { this.createdByName = createdByName; }
        public Instant getCreatedAt() { return createdAt; }
    }

    @Entity @Table(name = "employee_transactions")
    public static class EmployeeTransaction {
        @Id private UUID id = UUID.randomUUID();
        @Column(name = "tenant_id", nullable = false) private UUID tenantId;
        @Column(name = "employee_id", nullable = false) private UUID employeeId;
        @Column(name = "client_id") private UUID clientId;
        @Column(name = "txn_category", nullable = false) private String txnCategory; // ADDITION, DEDUCTION, JOINING_FEE, LOAN, ADVANCE, REIMBURSEMENT
        @Column(name = "txn_type", nullable = false) private String txnType;
        @Column(nullable = false) private String name;
        @Column(name = "period_year", nullable = false) private int periodYear;
        @Column(name = "period_month", nullable = false) private int periodMonth;
        @Column(name = "total_amount", precision = 19, scale = 4) private BigDecimal totalAmount = BigDecimal.ZERO;
        @Column(name = "installment_amount", precision = 19, scale = 4) private BigDecimal installmentAmount = BigDecimal.ZERO;
        @Column(name = "installments_total") private int installmentsTotal = 1;
        @Column(name = "installments_paid") private int installmentsPaid = 0;
        @Column(name = "paid_amount", precision = 19, scale = 4) private BigDecimal paidAmount = BigDecimal.ZERO;
        @Column(name = "outstanding_amount", precision = 19, scale = 4) private BigDecimal outstandingAmount = BigDecimal.ZERO;
        private int priority = 10;
        private boolean refundable = false;
        private boolean recurring = false;
        private boolean authorized = true;
        @Column(name = "authorization_ref") private String authorizationRef;
        @Column(name = "used_in_paysheet_id") private UUID usedInPaysheetId;
        private String remarks;
        @Column(name = "approval_status", nullable = false) private String approvalStatus = "APPROVED";
        @Column(nullable = false) private String status = "ACTIVE";
        @Column(name = "created_at", nullable = false) private Instant createdAt = Instant.now();
        @Version private Long version = 0L;

        public UUID getId() { return id; } public void setId(UUID id) { this.id = id; }
        public UUID getTenantId() { return tenantId; } public void setTenantId(UUID tenantId) { this.tenantId = tenantId; }
        public UUID getEmployeeId() { return employeeId; } public void setEmployeeId(UUID employeeId) { this.employeeId = employeeId; }
        public UUID getClientId() { return clientId; } public void setClientId(UUID clientId) { this.clientId = clientId; }
        public String getTxnCategory() { return txnCategory; } public void setTxnCategory(String txnCategory) { this.txnCategory = txnCategory; }
        public String getTxnType() { return txnType; } public void setTxnType(String txnType) { this.txnType = txnType; }
        public String getName() { return name; } public void setName(String name) { this.name = name; }
        public int getPeriodYear() { return periodYear; } public void setPeriodYear(int periodYear) { this.periodYear = periodYear; }
        public int getPeriodMonth() { return periodMonth; } public void setPeriodMonth(int periodMonth) { this.periodMonth = periodMonth; }
        public BigDecimal getTotalAmount() { return totalAmount; } public void setTotalAmount(BigDecimal totalAmount) { this.totalAmount = totalAmount; }
        public BigDecimal getInstallmentAmount() { return installmentAmount; } public void setInstallmentAmount(BigDecimal v) { this.installmentAmount = v; }
        public int getInstallmentsTotal() { return installmentsTotal; } public void setInstallmentsTotal(int v) { this.installmentsTotal = v; }
        public int getInstallmentsPaid() { return installmentsPaid; } public void setInstallmentsPaid(int v) { this.installmentsPaid = v; }
        public BigDecimal getPaidAmount() { return paidAmount; } public void setPaidAmount(BigDecimal v) { this.paidAmount = v; }
        public BigDecimal getOutstandingAmount() { return outstandingAmount; } public void setOutstandingAmount(BigDecimal v) { this.outstandingAmount = v; }
        public boolean isAuthorized() { return authorized; } public void setAuthorized(boolean authorized) { this.authorized = authorized; }
        public String getAuthorizationRef() { return authorizationRef; } public void setAuthorizationRef(String v) { this.authorizationRef = v; }
        public UUID getUsedInPaysheetId() { return usedInPaysheetId; } public void setUsedInPaysheetId(UUID v) { this.usedInPaysheetId = v; }
        public String getRemarks() { return remarks; } public void setRemarks(String remarks) { this.remarks = remarks; }
        public String getApprovalStatus() { return approvalStatus; } public void setApprovalStatus(String approvalStatus) { this.approvalStatus = approvalStatus; }
        public String getStatus() { return status; } public void setStatus(String status) { this.status = status; }
    }

    @Entity @Table(name = "employee_exits")
    public static class EmployeeExit {
        @Id private UUID id = UUID.randomUUID();
        @Column(name = "tenant_id", nullable = false) private UUID tenantId;
        @Column(name = "employee_id", nullable = false) private UUID employeeId;
        @Column(name = "exit_type", nullable = false) private String exitType = "RESIGNATION";
        @Column(name = "resignation_date") private LocalDate resignationDate;
        @Column(name = "last_working_day") private LocalDate lastWorkingDay;
        private String reason;
        @Column(name = "pending_wages", precision = 19, scale = 4) private BigDecimal pendingWages = BigDecimal.ZERO;
        @Column(name = "ot_amount", precision = 19, scale = 4) private BigDecimal otAmount = BigDecimal.ZERO;
        @Column(name = "leave_encashment", precision = 19, scale = 4) private BigDecimal leaveEncashment = BigDecimal.ZERO;
        @Column(name = "bonus_gratuity", precision = 19, scale = 4) private BigDecimal bonusGratuity = BigDecimal.ZERO;
        @Column(precision = 19, scale = 4) private BigDecimal recoveries = BigDecimal.ZERO;
        @Column(name = "net_settlement", precision = 19, scale = 4) private BigDecimal netSettlement = BigDecimal.ZERO;
        @Column(name = "payment_ref") private String paymentRef;
        @Column(name = "approval_status") private String approvalStatus = "DRAFT";
        private String status = "INITIATED";
        @Column(name = "created_at", nullable = false) private Instant createdAt = Instant.now();

        public UUID getId() { return id; } public void setId(UUID id) { this.id = id; }
        public UUID getTenantId() { return tenantId; } public void setTenantId(UUID tenantId) { this.tenantId = tenantId; }
        public UUID getEmployeeId() { return employeeId; } public void setEmployeeId(UUID employeeId) { this.employeeId = employeeId; }
        public String getExitType() { return exitType; } public void setExitType(String exitType) { this.exitType = exitType; }
        public LocalDate getResignationDate() { return resignationDate; } public void setResignationDate(LocalDate v) { this.resignationDate = v; }
        public LocalDate getLastWorkingDay() { return lastWorkingDay; } public void setLastWorkingDay(LocalDate v) { this.lastWorkingDay = v; }
        public String getReason() { return reason; } public void setReason(String reason) { this.reason = reason; }
        public BigDecimal getPendingWages() { return pendingWages; } public void setPendingWages(BigDecimal v) { this.pendingWages = v; }
        public BigDecimal getOtAmount() { return otAmount; } public void setOtAmount(BigDecimal v) { this.otAmount = v; }
        public BigDecimal getLeaveEncashment() { return leaveEncashment; } public void setLeaveEncashment(BigDecimal v) { this.leaveEncashment = v; }
        public BigDecimal getBonusGratuity() { return bonusGratuity; } public void setBonusGratuity(BigDecimal v) { this.bonusGratuity = v; }
        public BigDecimal getRecoveries() { return recoveries; } public void setRecoveries(BigDecimal v) { this.recoveries = v; }
        public BigDecimal getNetSettlement() { return netSettlement; } public void setNetSettlement(BigDecimal v) { this.netSettlement = v; }
        public String getPaymentRef() { return paymentRef; } public void setPaymentRef(String v) { this.paymentRef = v; }
        public String getApprovalStatus() { return approvalStatus; } public void setApprovalStatus(String v) { this.approvalStatus = v; }
        public String getStatus() { return status; } public void setStatus(String status) { this.status = status; }
    }
}
