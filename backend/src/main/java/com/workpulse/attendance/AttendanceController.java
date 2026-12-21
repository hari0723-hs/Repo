package com.workpulse.attendance;

import com.workpulse.common.ApiException;
import com.workpulse.common.AuditService;
import com.workpulse.common.AuthenticatedUser;
import com.workpulse.common.TenantContext;
import com.workpulse.employee.EmployeeController;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.*;

@RestController
@RequestMapping("/api/v1")
public class AttendanceController {

    public interface AttRepo extends JpaRepository<AttendanceEntities.AttendanceRecord, UUID> {
        List<AttendanceEntities.AttendanceRecord> findByTenantIdAndPeriodYearAndPeriodMonth(UUID tenantId, int year, int month);
        Optional<AttendanceEntities.AttendanceRecord> findByIdAndTenantId(UUID id, UUID tenantId);
        Optional<AttendanceEntities.AttendanceRecord> findByTenantIdAndEmployeeIdAndPeriodYearAndPeriodMonth(
                UUID tenantId, UUID employeeId, int year, int month);
    }
    public interface LeaveRepo extends JpaRepository<AttendanceEntities.LeaveRequest, UUID> {
        List<AttendanceEntities.LeaveRequest> findByTenantIdOrderByCreatedAtDesc(UUID tenantId);
        Optional<AttendanceEntities.LeaveRequest> findByIdAndTenantId(UUID id, UUID tenantId);
    }

    private final AttRepo attRepo;
    private final LeaveRepo leaveRepo;
    private final EmployeeController.EmployeeRepo empRepo;
    private final AuditService auditService;

    public AttendanceController(AttRepo attRepo, LeaveRepo leaveRepo, EmployeeController.EmployeeRepo empRepo, AuditService auditService) {
        this.attRepo = attRepo;
        this.leaveRepo = leaveRepo;
        this.empRepo = empRepo;
        this.auditService = auditService;
    }

    @GetMapping("/attendance")
    public List<AttendanceEntities.AttendanceRecord> list(
            @RequestParam int year,
            @RequestParam int month,
            @RequestParam(required = false) UUID clientId) {
        UUID tenantId = TenantContext.requireTenantId();
        return attRepo.findByTenantIdAndPeriodYearAndPeriodMonth(tenantId, year, month).stream()
                .filter(a -> clientId == null || clientId.equals(a.getClientId()))
                .toList();
    }

    @PostMapping("/attendance")
    @Transactional
    public AttendanceEntities.AttendanceRecord upsert(@RequestBody AttendanceEntities.AttendanceRecord req) {
        UUID tenantId = TenantContext.requireTenantId();
        empRepo.findByIdAndTenantId(req.getEmployeeId(), tenantId)
                .orElseThrow(() -> ApiException.notFound("Employee not found in tenant"));
        if (req.getSalaryDays() == null || req.getSalaryDays().compareTo(BigDecimal.ZERO) <= 0) {
            throw ApiException.badRequest("ZERO_DIVISOR", "Salary divisor days must be positive");
        }
        var existing = attRepo.findByTenantIdAndEmployeeIdAndPeriodYearAndPeriodMonth(
                tenantId, req.getEmployeeId(), req.getPeriodYear(), req.getPeriodMonth());
        if (existing.isPresent() && existing.get().isLocked()) {
            throw ApiException.conflict("ATTENDANCE_LOCKED", "Attendance record is locked and cannot be overwritten");
        }
        AttendanceEntities.AttendanceRecord a = existing.orElseGet(AttendanceEntities.AttendanceRecord::new);
        a.setTenantId(tenantId);
        a.setEmployeeId(req.getEmployeeId());
        a.setClientId(req.getClientId());
        a.setContractId(req.getContractId());
        a.setPeriodYear(req.getPeriodYear());
        a.setPeriodMonth(req.getPeriodMonth());
        a.setSalaryDays(req.getSalaryDays());
        a.setPresentDays(req.getPresentDays());
        a.setAbsentDays(req.getAbsentDays());
        a.setHalfDays(req.getHalfDays());
        a.setWeeklyOffs(req.getWeeklyOffs());
        a.setPaidLeaveDays(req.getPaidLeaveDays());
        a.setHolidays(req.getHolidays());
        a.setLopDays(req.getLopDays());
        a.setOtHours(req.getOtHours());
        a.setRelieverDays(req.getRelieverDays());
        a.setDoubleDutyDays(req.getDoubleDutyDays());
        a.setPaidDays(req.getPaidDays());
        a.setBillableDays(req.getBillableDays() != null && req.getBillableDays().compareTo(BigDecimal.ZERO) > 0
                ? req.getBillableDays() : req.getPaidDays());
        a.setOtBillHours(req.getOtBillHours() != null && req.getOtBillHours().compareTo(BigDecimal.ZERO) > 0
                ? req.getOtBillHours() : req.getOtHours());
        a.setDailyGridJson(req.getDailyGridJson());
        a.setRemarks(req.getRemarks());
        if (a.getStatus() == null || a.getStatus().isBlank()) a.setStatus("DRAFT");
        return attRepo.save(a);
    }

    @PostMapping("/attendance/validate")
    public Map<String, Object> validate(@RequestParam int year, @RequestParam int month) {
        UUID tenantId = TenantContext.requireTenantId();
        var records = attRepo.findByTenantIdAndPeriodYearAndPeriodMonth(tenantId, year, month);
        List<String> issues = new ArrayList<>();
        for (var r : records) {
            if (r.getPaidDays().compareTo(r.getSalaryDays().add(BigDecimal.valueOf(10))) > 0) {
                issues.add("Employee " + r.getEmployeeId() + ": paid days exceed reasonable limit");
            }
            if (r.getPaidDays().compareTo(BigDecimal.ZERO) < 0) {
                issues.add("Employee " + r.getEmployeeId() + ": negative paid days");
            }
        }
        return Map.of("valid", issues.isEmpty(), "count", records.size(), "issues", issues);
    }

    @PostMapping("/attendance/{id}/submit")
    @Transactional
    public AttendanceEntities.AttendanceRecord submit(@PathVariable UUID id) {
        AuthenticatedUser user = TenantContext.requireUser();
        var a = attRepo.findByIdAndTenantId(id, user.tenantId()).orElseThrow(() -> ApiException.notFound("Attendance not found"));
        if (a.isLocked()) throw ApiException.conflict("ATTENDANCE_LOCKED", "Record is locked");
        a.setStatus("SUBMITTED");
        a.setSubmittedBy(user.fullName());
        return attRepo.save(a);
    }

    @PostMapping("/attendance/{id}/approve")
    @Transactional
    public AttendanceEntities.AttendanceRecord approve(@PathVariable UUID id) {
        AuthenticatedUser user = TenantContext.requireUser();
        var a = attRepo.findByIdAndTenantId(id, user.tenantId()).orElseThrow(() -> ApiException.notFound("Attendance not found"));
        a.setStatus("APPROVED");
        a.setApprovedBy(user.fullName());
        a.setApprovedAt(Instant.now());
        auditService.record(user.tenantId(), "ATTENDANCE", "APPROVE", "ATTENDANCE", id.toString(), "Attendance approved", "{}");
        return attRepo.save(a);
    }

    @PostMapping("/attendance/{id}/lock")
    @Transactional
    public AttendanceEntities.AttendanceRecord lock(@PathVariable UUID id) {
        AuthenticatedUser user = TenantContext.requireUser();
        var a = attRepo.findByIdAndTenantId(id, user.tenantId()).orElseThrow(() -> ApiException.notFound("Attendance not found"));
        if (!"APPROVED".equalsIgnoreCase(a.getStatus())) {
            throw ApiException.badRequest("NOT_APPROVED", "Attendance must be approved before locking");
        }
        a.setLocked(true);
        a.setStatus("LOCKED");
        return attRepo.save(a);
    }

    @GetMapping("/leaves")
    public List<AttendanceEntities.LeaveRequest> listLeaves() {
        return leaveRepo.findByTenantIdOrderByCreatedAtDesc(TenantContext.requireTenantId());
    }

    @PostMapping("/leaves")
    @Transactional
    public AttendanceEntities.LeaveRequest createLeave(@RequestBody AttendanceEntities.LeaveRequest lr) {
        lr.setId(UUID.randomUUID());
        lr.setTenantId(TenantContext.requireTenantId());
        return leaveRepo.save(lr);
    }

    @PostMapping("/leaves/{id}/approve")
    @Transactional
    public AttendanceEntities.LeaveRequest approveLeave(@PathVariable UUID id) {
        AuthenticatedUser user = TenantContext.requireUser();
        var lr = leaveRepo.findByIdAndTenantId(id, user.tenantId()).orElseThrow(() -> ApiException.notFound("Leave not found"));
        lr.setStatus("APPROVED");
        lr.setApproverName(user.fullName());
        return leaveRepo.save(lr);
    }
}
