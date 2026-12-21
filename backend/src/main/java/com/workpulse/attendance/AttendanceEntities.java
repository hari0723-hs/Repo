package com.workpulse.attendance;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;
import java.util.UUID;

public final class AttendanceEntities {
    private AttendanceEntities() {}

    @Entity @Table(name = "attendance_records", uniqueConstraints = @UniqueConstraint(columnNames = {"tenant_id", "employee_id", "period_year", "period_month"}))
    public static class AttendanceRecord {
        @Id private UUID id = UUID.randomUUID();
        @Column(name = "tenant_id", nullable = false) private UUID tenantId;
        @Column(name = "employee_id", nullable = false) private UUID employeeId;
        @Column(name = "client_id") private UUID clientId;
        @Column(name = "contract_id") private UUID contractId;
        @Column(name = "period_year", nullable = false) private int periodYear;
        @Column(name = "period_month", nullable = false) private int periodMonth;
        @Column(name = "salary_days", precision = 10, scale = 4) private BigDecimal salaryDays = BigDecimal.valueOf(26);
        @Column(name = "present_days", precision = 10, scale = 4) private BigDecimal presentDays = BigDecimal.ZERO;
        @Column(name = "absent_days", precision = 10, scale = 4) private BigDecimal absentDays = BigDecimal.ZERO;
        @Column(name = "half_days", precision = 10, scale = 4) private BigDecimal halfDays = BigDecimal.ZERO;
        @Column(name = "weekly_offs", precision = 10, scale = 4) private BigDecimal weeklyOffs = BigDecimal.ZERO;
        @Column(name = "paid_leave_days", precision = 10, scale = 4) private BigDecimal paidLeaveDays = BigDecimal.ZERO;
        @Column(precision = 10, scale = 4) private BigDecimal holidays = BigDecimal.ZERO;
        @Column(name = "lop_days", precision = 10, scale = 4) private BigDecimal lopDays = BigDecimal.ZERO;
        @Column(name = "ot_hours", precision = 10, scale = 4) private BigDecimal otHours = BigDecimal.ZERO;
        @Column(name = "reliever_days", precision = 10, scale = 4) private BigDecimal relieverDays = BigDecimal.ZERO;
        @Column(name = "double_duty_days", precision = 10, scale = 4) private BigDecimal doubleDutyDays = BigDecimal.ZERO;
        @Column(name = "paid_days", precision = 10, scale = 4) private BigDecimal paidDays = BigDecimal.ZERO;
        @Column(name = "billable_days", precision = 10, scale = 4) private BigDecimal billableDays = BigDecimal.ZERO;
        @Column(name = "ot_bill_hours", precision = 10, scale = 4) private BigDecimal otBillHours = BigDecimal.ZERO;
        @Column(name = "daily_grid_json", columnDefinition = "TEXT") private String dailyGridJson = "{}";
        @Column(nullable = false) private String status = "DRAFT";
        private boolean locked = false;
        @Column(name = "submitted_by") private String submittedBy;
        @Column(name = "approved_by") private String approvedBy;
        @Column(name = "approved_at") private Instant approvedAt;
        private String remarks;
        @Version private Long version = 0L;

        public UUID getId() { return id; } public void setId(UUID id) { this.id = id; }
        public UUID getTenantId() { return tenantId; } public void setTenantId(UUID tenantId) { this.tenantId = tenantId; }
        public UUID getEmployeeId() { return employeeId; } public void setEmployeeId(UUID employeeId) { this.employeeId = employeeId; }
        public UUID getClientId() { return clientId; } public void setClientId(UUID clientId) { this.clientId = clientId; }
        public UUID getContractId() { return contractId; } public void setContractId(UUID contractId) { this.contractId = contractId; }
        public int getPeriodYear() { return periodYear; } public void setPeriodYear(int periodYear) { this.periodYear = periodYear; }
        public int getPeriodMonth() { return periodMonth; } public void setPeriodMonth(int periodMonth) { this.periodMonth = periodMonth; }
        public BigDecimal getSalaryDays() { return salaryDays; } public void setSalaryDays(BigDecimal salaryDays) { this.salaryDays = salaryDays; }
        public BigDecimal getPresentDays() { return presentDays; } public void setPresentDays(BigDecimal presentDays) { this.presentDays = presentDays; }
        public BigDecimal getAbsentDays() { return absentDays; } public void setAbsentDays(BigDecimal absentDays) { this.absentDays = absentDays; }
        public BigDecimal getHalfDays() { return halfDays; } public void setHalfDays(BigDecimal halfDays) { this.halfDays = halfDays; }
        public BigDecimal getWeeklyOffs() { return weeklyOffs; } public void setWeeklyOffs(BigDecimal weeklyOffs) { this.weeklyOffs = weeklyOffs; }
        public BigDecimal getPaidLeaveDays() { return paidLeaveDays; } public void setPaidLeaveDays(BigDecimal paidLeaveDays) { this.paidLeaveDays = paidLeaveDays; }
        public BigDecimal getHolidays() { return holidays; } public void setHolidays(BigDecimal holidays) { this.holidays = holidays; }
        public BigDecimal getLopDays() { return lopDays; } public void setLopDays(BigDecimal lopDays) { this.lopDays = lopDays; }
        public BigDecimal getOtHours() { return otHours; } public void setOtHours(BigDecimal otHours) { this.otHours = otHours; }
        public BigDecimal getRelieverDays() { return relieverDays; } public void setRelieverDays(BigDecimal relieverDays) { this.relieverDays = relieverDays; }
        public BigDecimal getDoubleDutyDays() { return doubleDutyDays; } public void setDoubleDutyDays(BigDecimal doubleDutyDays) { this.doubleDutyDays = doubleDutyDays; }
        public BigDecimal getPaidDays() { return paidDays; } public void setPaidDays(BigDecimal paidDays) { this.paidDays = paidDays; }
        public BigDecimal getBillableDays() { return billableDays; } public void setBillableDays(BigDecimal billableDays) { this.billableDays = billableDays; }
        public BigDecimal getOtBillHours() { return otBillHours; } public void setOtBillHours(BigDecimal otBillHours) { this.otBillHours = otBillHours; }
        public String getDailyGridJson() { return dailyGridJson; } public void setDailyGridJson(String dailyGridJson) { this.dailyGridJson = dailyGridJson; }
        public String getStatus() { return status; } public void setStatus(String status) { this.status = status; }
        public boolean isLocked() { return locked; } public void setLocked(boolean locked) { this.locked = locked; }
        public String getSubmittedBy() { return submittedBy; } public void setSubmittedBy(String submittedBy) { this.submittedBy = submittedBy; }
        public String getApprovedBy() { return approvedBy; } public void setApprovedBy(String approvedBy) { this.approvedBy = approvedBy; }
        public Instant getApprovedAt() { return approvedAt; } public void setApprovedAt(Instant approvedAt) { this.approvedAt = approvedAt; }
        public String getRemarks() { return remarks; } public void setRemarks(String remarks) { this.remarks = remarks; }
    }

    @Entity @Table(name = "leave_requests")
    public static class LeaveRequest {
        @Id private UUID id = UUID.randomUUID();
        @Column(name = "tenant_id", nullable = false) private UUID tenantId;
        @Column(name = "employee_id", nullable = false) private UUID employeeId;
        @Column(name = "leave_type", nullable = false) private String leaveType;
        @Column(name = "start_date", nullable = false) private LocalDate startDate;
        @Column(name = "end_date", nullable = false) private LocalDate endDate;
        @Column(precision = 8, scale = 2) private BigDecimal days = BigDecimal.ONE;
        @Column(name = "half_day") private boolean halfDay = false;
        private String reason;
        @Column(name = "approver_name") private String approverName;
        @Column(nullable = false) private String status = "PENDING";
        @Column(name = "created_at", nullable = false) private Instant createdAt = Instant.now();

        public UUID getId() { return id; } public void setId(UUID id) { this.id = id; }
        public UUID getTenantId() { return tenantId; } public void setTenantId(UUID tenantId) { this.tenantId = tenantId; }
        public UUID getEmployeeId() { return employeeId; } public void setEmployeeId(UUID employeeId) { this.employeeId = employeeId; }
        public String getLeaveType() { return leaveType; } public void setLeaveType(String leaveType) { this.leaveType = leaveType; }
        public LocalDate getStartDate() { return startDate; } public void setStartDate(LocalDate startDate) { this.startDate = startDate; }
        public LocalDate getEndDate() { return endDate; } public void setEndDate(LocalDate endDate) { this.endDate = endDate; }
        public BigDecimal getDays() { return days; } public void setDays(BigDecimal days) { this.days = days; }
        public boolean isHalfDay() { return halfDay; } public void setHalfDay(boolean halfDay) { this.halfDay = halfDay; }
        public String getReason() { return reason; } public void setReason(String reason) { this.reason = reason; }
        public String getApproverName() { return approverName; } public void setApproverName(String approverName) { this.approverName = approverName; }
        public String getStatus() { return status; } public void setStatus(String status) { this.status = status; }
    }
}
