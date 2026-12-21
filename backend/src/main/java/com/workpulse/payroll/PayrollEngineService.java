package com.workpulse.payroll;

import com.workpulse.attendance.AttendanceController;
import com.workpulse.common.*;
import com.workpulse.customer.CustomerController;
import com.workpulse.employee.EmployeeController;
import com.workpulse.employee.EmployeeEntities;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.Instant;
import java.util.*;

@Service
public class PayrollEngineService {

    public interface RunRepo extends JpaRepository<PayrollEntities.PayrollRun, UUID> {
        List<PayrollEntities.PayrollRun> findByTenantIdOrderByPeriodYearDescPeriodMonthDescCreatedAtDesc(UUID tenantId);
        Optional<PayrollEntities.PayrollRun> findByIdAndTenantId(UUID id, UUID tenantId);
    }
    public interface PaysheetRepo extends JpaRepository<PayrollEntities.Paysheet, UUID> {
        List<PayrollEntities.Paysheet> findByTenantIdAndPayrollRunIdOrderBySerialNoAsc(UUID tenantId, UUID runId);
        Optional<PayrollEntities.Paysheet> findByIdAndTenantId(UUID id, UUID tenantId);
        List<PayrollEntities.Paysheet> findByTenantIdAndEmployeeIdAndPublishedTrue(UUID tenantId, UUID employeeId);
        List<PayrollEntities.Paysheet> findByTenantIdAndPeriodYearAndPeriodMonth(UUID tenantId, int year, int month);
    }
    public interface BatchRepo extends JpaRepository<PayrollEntities.PaymentBatch, UUID> {
        List<PayrollEntities.PaymentBatch> findByTenantIdOrderByCreatedAtDesc(UUID tenantId);
        Optional<PayrollEntities.PaymentBatch> findByIdAndTenantId(UUID id, UUID tenantId);
    }

    private final RunRepo runRepo;
    private final PaysheetRepo paysheetRepo;
    private final BatchRepo batchRepo;
    private final EmployeeController.EmployeeRepo empRepo;
    private final EmployeeController.TxnRepo txnRepo;
    private final AttendanceController.AttRepo attRepo;
    private final CustomerController.ClientRepo clientRepo;
    private final AuditService auditService;

    public PayrollEngineService(
            RunRepo runRepo,
            PaysheetRepo paysheetRepo,
            BatchRepo batchRepo,
            EmployeeController.EmployeeRepo empRepo,
            EmployeeController.TxnRepo txnRepo,
            AttendanceController.AttRepo attRepo,
            CustomerController.ClientRepo clientRepo,
            AuditService auditService) {
        this.runRepo = runRepo;
        this.paysheetRepo = paysheetRepo;
        this.batchRepo = batchRepo;
        this.empRepo = empRepo;
        this.txnRepo = txnRepo;
        this.attRepo = attRepo;
        this.clientRepo = clientRepo;
        this.auditService = auditService;
    }

    public Map<String, Object> validateRun(UUID tenantId, int year, int month, UUID clientId) {
        List<EmployeeEntities.Employee> emps = clientId != null
                ? empRepo.findByTenantIdAndClientId(tenantId, clientId)
                : empRepo.findByTenantIdOrderByEmployeeCodeAsc(tenantId);
        List<Map<String, String>> errors = new ArrayList<>();
        int ready = 0;
        for (var e : emps) {
            if (!"ACTIVE".equalsIgnoreCase(e.getStatus())) continue;
            var attOpt = attRepo.findByTenantIdAndEmployeeIdAndPeriodYearAndPeriodMonth(tenantId, e.getId(), year, month);
            if (attOpt.isEmpty()) {
                errors.add(Map.of("employeeCode", e.getEmployeeCode(), "type", "MISSING_ATTENDANCE",
                        "message", "Attendance record missing for " + year + "-" + String.format("%02d", month)));
                continue;
            }
            var att = attOpt.get();
            if (!"APPROVED".equalsIgnoreCase(att.getStatus()) && !"LOCKED".equalsIgnoreCase(att.getStatus())) {
                errors.add(Map.of("employeeCode", e.getEmployeeCode(), "type", "UNAPPROVED_ATTENDANCE",
                        "message", "Attendance is " + att.getStatus() + " (must be APPROVED or LOCKED)"));
                continue;
            }
            if (MaskingUtils.bd(e.getSalaryDivisor()).compareTo(BigDecimal.ZERO) <= 0) {
                errors.add(Map.of("employeeCode", e.getEmployeeCode(), "type", "ZERO_DIVISOR",
                        "message", "Salary divisor must be greater than zero"));
                continue;
            }
            ready++;
        }
        return Map.of("valid", errors.isEmpty(), "readyEmployees", ready, "errors", errors);
    }

    @Transactional
    public PayrollEntities.PayrollRun calculateRun(UUID tenantId, int year, int month, UUID clientId,
                                                   String runType, String runCodeOverride, String remarks) {
        AuthenticatedUser actor = TenantContext.get();
        String runCode = (runCodeOverride != null && !runCodeOverride.isBlank())
                ? runCodeOverride.trim().toUpperCase()
                : "PAY-" + year + String.format("%02d", month) + "-" + UUID.randomUUID().toString().substring(0, 6).toUpperCase();

        PayrollEntities.PayrollRun run = new PayrollEntities.PayrollRun();
        run.setTenantId(tenantId);
        run.setCompanyId(actor != null ? actor.companyId() : null);
        run.setClientId(clientId);
        run.setRunCode(runCode);
        run.setRunType(runType != null ? runType.toUpperCase() : "REGULAR");
        run.setPeriodYear(year);
        run.setPeriodMonth(month);
        run.setState("CALCULATED");
        run.setApprovalStatus("PENDING_APPROVAL");
        run.setPublicationStatus("UNPUBLISHED");
        run.setPaymentStatus("UNPAID");
        run.setCreatedByUserId(actor != null ? actor.userId() : null);
        run.setRemarks(remarks);
        run = runRepo.save(run);

        List<EmployeeEntities.Employee> emps = clientId != null
                ? empRepo.findByTenantIdAndClientId(tenantId, clientId)
                : empRepo.findByTenantIdOrderByEmployeeCodeAsc(tenantId);

        BigDecimal sumGross = BigDecimal.ZERO;
        BigDecimal sumDed = BigDecimal.ZERO;
        BigDecimal sumNet = BigDecimal.ZERO;
        BigDecimal sumCtc = BigDecimal.ZERO;
        BigDecimal sumBill = BigDecimal.ZERO;
        BigDecimal sumMargin = BigDecimal.ZERO;
        int serial = 1;

        for (var e : emps) {
            if (!"ACTIVE".equalsIgnoreCase(e.getStatus())) continue;
            var attOpt = attRepo.findByTenantIdAndEmployeeIdAndPeriodYearAndPeriodMonth(tenantId, e.getId(), year, month);
            if (attOpt.isEmpty()) continue;
            var att = attOpt.get();

            BigDecimal divisor = MaskingUtils.bd(att.getSalaryDays()).compareTo(BigDecimal.ZERO) > 0
                    ? att.getSalaryDays()
                    : MaskingUtils.bd(e.getSalaryDivisor());
            if (divisor.compareTo(BigDecimal.ZERO) <= 0) {
                throw ApiException.badRequest("ZERO_DIVISOR", "Salary divisor must be > 0 for " + e.getEmployeeCode());
            }

            BigDecimal paidDays = MaskingUtils.bd(att.getPaidDays());
            BigDecimal billableDays = MaskingUtils.bd(att.getBillableDays());
            BigDecimal otHours = MaskingUtils.bd(att.getOtHours());
            BigDecimal otBillHours = MaskingUtils.bd(att.getOtBillHours());

            BigDecimal fixedGross = MaskingUtils.bd(e.getMonthlyGross());
            BigDecimal fixedBasic = MaskingUtils.bd(e.getMonthlyBasic());
            BigDecimal fixedDa = MaskingUtils.bd(e.getMonthlyDa());
            BigDecimal fixedHra = MaskingUtils.bd(e.getMonthlyHra());
            BigDecimal fixedAllowances = MaskingUtils.bd(e.getMonthlyAllowances());

            // If breakdown components were not explicitly populated, assign fixedGross as base earning
            BigDecimal baseMonthly = fixedBasic.add(fixedDa).add(fixedHra).add(fixedAllowances).compareTo(BigDecimal.ZERO) > 0
                    ? fixedBasic : fixedGross;

            BigDecimal earnedBasic = proration(baseMonthly, paidDays, divisor);
            BigDecimal earnedDa = proration(fixedDa, paidDays, divisor);
            BigDecimal earnedHra = proration(fixedHra, paidDays, divisor);
            BigDecimal earnedAllowances = proration(fixedAllowances, paidDays, divisor);

            BigDecimal otPay = otHours.multiply(MaskingUtils.bd(e.getOtPayRate())).setScale(2, RoundingMode.HALF_UP);

            // Fetch approved active employee transactions for this period
            var txns = txnRepo.findByTenantIdAndEmployeeIdAndPeriodYearAndPeriodMonthAndStatus(
                    tenantId, e.getId(), year, month, "ACTIVE");
            BigDecimal additions = BigDecimal.ZERO;
            BigDecimal otherDeductions = BigDecimal.ZERO;
            BigDecimal advanceRec = BigDecimal.ZERO;
            BigDecimal emiRec = BigDecimal.ZERO;
            BigDecimal bonus = BigDecimal.ZERO;
            BigDecimal incentives = BigDecimal.ZERO;
            for (var t : txns) {
                if (!"APPROVED".equalsIgnoreCase(t.getApprovalStatus())) continue;
                BigDecimal amt = MaskingUtils.bd(t.getInstallmentAmount());
                switch (t.getTxnCategory().toUpperCase()) {
                    case "ADDITION" -> {
                        if ("BONUS".equalsIgnoreCase(t.getTxnType())) bonus = bonus.add(amt);
                        else if ("INCENTIVE".equalsIgnoreCase(t.getTxnType())) incentives = incentives.add(amt);
                        else additions = additions.add(amt);
                    }
                    case "ADVANCE" -> { if (t.isAuthorized()) advanceRec = advanceRec.add(amt); }
                    case "LOAN" -> { if (t.isAuthorized()) emiRec = emiRec.add(amt); }
                    case "DEDUCTION", "JOINING_FEE" -> { if (t.isAuthorized()) otherDeductions = otherDeductions.add(amt); }
                    default -> {}
                }
            }

            BigDecimal grossEarnings = earnedBasic.add(earnedDa).add(earnedHra)
                    .add(earnedAllowances).add(otPay).add(incentives).add(bonus).add(additions)
                    .setScale(2, RoundingMode.HALF_UP);

            // Statutory calculations ONLY when explicitly flagged applicable on employee
            BigDecimal pfWages = e.isPfApplicable() ? earnedBasic.add(earnedDa).min(BigDecimal.valueOf(15000)) : BigDecimal.ZERO;
            BigDecimal epsWages = e.isPfApplicable() ? pfWages : BigDecimal.ZERO;
            BigDecimal edliWages = e.isPfApplicable() ? pfWages : BigDecimal.ZERO;
            BigDecimal empPf = e.isPfApplicable() ? pfWages.multiply(new BigDecimal("0.12")).setScale(0, RoundingMode.HALF_UP) : BigDecimal.ZERO;
            BigDecimal employerEps = e.isPfApplicable() ? epsWages.multiply(new BigDecimal("0.0833")).setScale(0, RoundingMode.HALF_UP) : BigDecimal.ZERO;
            BigDecimal employerEpf = e.isPfApplicable() ? empPf.subtract(employerEps).max(BigDecimal.ZERO) : BigDecimal.ZERO;
            BigDecimal edliCharge = e.isPfApplicable() ? edliWages.multiply(new BigDecimal("0.005")).setScale(0, RoundingMode.HALF_UP) : BigDecimal.ZERO;
            BigDecimal adminCharges = e.isPfApplicable() ? pfWages.multiply(new BigDecimal("0.005")).setScale(0, RoundingMode.HALF_UP) : BigDecimal.ZERO;

            BigDecimal esicWages = e.isEsicApplicable() && grossEarnings.compareTo(BigDecimal.valueOf(21000)) <= 0
                    ? grossEarnings : BigDecimal.ZERO;
            BigDecimal empEsic = esicWages.compareTo(BigDecimal.ZERO) > 0
                    ? esicWages.multiply(new BigDecimal("0.0075")).setScale(0, RoundingMode.CEILING) : BigDecimal.ZERO;
            BigDecimal employerEsic = esicWages.compareTo(BigDecimal.ZERO) > 0
                    ? esicWages.multiply(new BigDecimal("0.0325")).setScale(0, RoundingMode.CEILING) : BigDecimal.ZERO;

            BigDecimal pt = e.isPtApplicable() && grossEarnings.compareTo(BigDecimal.valueOf(10000)) > 0
                    ? BigDecimal.valueOf(200) : BigDecimal.ZERO;

            BigDecimal totalDeductions = empPf.add(empEsic).add(pt).add(advanceRec).add(emiRec).add(otherDeductions)
                    .setScale(2, RoundingMode.HALF_UP);
            BigDecimal netSalary = grossEarnings.subtract(totalDeductions).setScale(2, RoundingMode.HALF_UP);

            // CTC = Gross + non-duplicated employer costs (EPF + EPS equals total employer PF; never add EPS twice!)
            BigDecimal extraEmpCost = MaskingUtils.bd(e.getExtraEmployerCost()).setScale(2, RoundingMode.HALF_UP);
            BigDecimal totalCtc = grossEarnings
                    .add(employerEpf)
                    .add(employerEps)
                    .add(employerEsic)
                    .add(edliCharge)
                    .add(adminCharges)
                    .add(extraEmpCost)
                    .setScale(2, RoundingMode.HALF_UP);

            // Independent Client Billing calculation (zero if internal employee without client)
            BigDecimal billingAmount = BigDecimal.ZERO;
            String clientName = null;
            if (e.getClientId() != null) {
                clientName = clientRepo.findByIdAndTenantId(e.getClientId(), tenantId)
                        .map(c -> c.getName()).orElse("Client");
                BigDecimal baseBill = proration(MaskingUtils.bd(e.getMonthlyBillingRate()), billableDays, divisor);
                BigDecimal otBill = otBillHours.multiply(MaskingUtils.bd(e.getOtBillRate())).setScale(2, RoundingMode.HALF_UP);
                billingAmount = baseBill.add(otBill).setScale(2, RoundingMode.HALF_UP);
            }
            BigDecimal directMargin = billingAmount.subtract(totalCtc).setScale(2, RoundingMode.HALF_UP);

            PayrollEntities.Paysheet ps = new PayrollEntities.Paysheet();
            ps.setTenantId(tenantId);
            ps.setPayrollRunId(run.getId());
            ps.setEmployeeId(e.getId());
            ps.setClientId(e.getClientId());
            ps.setContractId(e.getContractId());
            ps.setPeriodYear(year);
            ps.setPeriodMonth(month);
            ps.setSerialNo(serial++);
            ps.setEmployeeCode(e.getEmployeeCode());
            ps.setEmployeeName(e.getFullName());
            ps.setClientName(clientName);
            ps.setDesignation(e.getDesignation());
            ps.setDepartment(e.getDepartment());
            ps.setDoj(e.getDoj());
            ps.setUan(e.getUan());
            ps.setEsicNumber(e.getEsicNumber());
            ps.setSalaryDays(divisor);
            ps.setPresentDays(att.getPresentDays());
            ps.setWeeklyOffs(att.getWeeklyOffs());
            ps.setPaidLeaveDays(att.getPaidLeaveDays());
            ps.setHolidays(att.getHolidays());
            ps.setAbsentDays(att.getAbsentDays());
            ps.setLopDays(att.getLopDays());
            ps.setPaidDays(paidDays);
            ps.setOtHours(otHours);
            ps.setFixedBasic(fixedBasic);
            ps.setFixedDa(fixedDa);
            ps.setFixedHra(fixedHra);
            ps.setFixedGross(fixedGross);
            ps.setEarnedBasic(earnedBasic);
            ps.setEarnedDa(earnedDa);
            ps.setEarnedHra(earnedHra);
            ps.setEarnedAllowances(earnedAllowances);
            ps.setOtAmount(otPay);
            ps.setIncentives(incentives);
            ps.setBonus(bonus);
            ps.setOtherAdditions(additions);
            ps.setGrossEarnings(grossEarnings);
            ps.setPfWages(pfWages);
            ps.setEpsWages(epsWages);
            ps.setEdliWages(edliWages);
            ps.setEsicWages(esicWages);
            ps.setEmployeePf(empPf);
            ps.setEmployeeEsic(empEsic);
            ps.setPt(pt);
            ps.setAdvanceRecovery(advanceRec);
            ps.setEmiRecovery(emiRec);
            ps.setOtherDeductions(otherDeductions);
            ps.setTotalDeductions(totalDeductions);
            ps.setNetSalary(netSalary);
            ps.setEmployerEpf(employerEpf);
            ps.setEmployerEps(employerEps);
            ps.setEmployerEsic(employerEsic);
            ps.setEdliCharge(edliCharge);
            ps.setAdminCharges(adminCharges);
            ps.setAdditionalEmployerCost(extraEmpCost);
            ps.setTotalCtc(totalCtc);
            ps.setPayableAmount(netSalary);
            ps.setBillableDays(billableDays);
            ps.setBillingAmount(billingAmount);
            ps.setDirectMargin(directMargin);
            ps.setApprovalStatus("PENDING_APPROVAL");
            ps.setPaymentStatus("UNPAID");
            ps.setCalculationTraceJson(String.format(
                    "{\"divisor\":\"%s\",\"paidDays\":\"%s\",\"billableDays\":\"%s\",\"earnedBase\":\"%s\",\"otPay\":\"%s\",\"additions\":\"%s\",\"gross\":\"%s\",\"deductions\":\"%s\",\"net\":\"%s\",\"extraCost\":\"%s\",\"ctc\":\"%s\",\"billing\":\"%s\",\"margin\":\"%s\",\"formulaVersion\":\"v1.0\"}",
                    divisor.toPlainString(), paidDays.toPlainString(), billableDays.toPlainString(),
                    earnedBasic.toPlainString(), otPay.toPlainString(), additions.toPlainString(),
                    grossEarnings.toPlainString(), totalDeductions.toPlainString(), netSalary.toPlainString(),
                    extraEmpCost.toPlainString(), totalCtc.toPlainString(), billingAmount.toPlainString(),
                    directMargin.toPlainString()));
            paysheetRepo.save(ps);

            sumGross = sumGross.add(grossEarnings);
            sumDed = sumDed.add(totalDeductions);
            sumNet = sumNet.add(netSalary);
            sumCtc = sumCtc.add(totalCtc);
            sumBill = sumBill.add(billingAmount);
            sumMargin = sumMargin.add(directMargin);
        }

        run.setEmployeeCount(serial - 1);
        run.setTotalGross(sumGross);
        run.setTotalDeductions(sumDed);
        run.setTotalNet(sumNet);
        run.setTotalCtc(sumCtc);
        run.setTotalBilling(sumBill);
        run.setTotalMargin(sumMargin);
        run = runRepo.save(run);

        auditService.record(tenantId, "PAYROLL", "CALCULATE", "PAYROLL_RUN", run.getId().toString(),
                "Payroll calculated", "{\"runCode\":\"" + run.getRunCode() + "\",\"employees\":" + run.getEmployeeCount() + "}");
        return run;
    }

    @Transactional
    public PayrollEntities.PayrollRun transition(UUID tenantId, UUID runId, String action, String reason) {
        AuthenticatedUser actor = TenantContext.requireUser();
        PayrollEntities.PayrollRun run = runRepo.findByIdAndTenantId(runId, tenantId)
                .orElseThrow(() -> ApiException.notFound("Payroll run not found"));
        var sheets = paysheetRepo.findByTenantIdAndPayrollRunIdOrderBySerialNoAsc(tenantId, runId);

        switch (action.toUpperCase()) {
            case "SUBMIT" -> {
                if (run.isLocked()) throw ApiException.conflict("LOCKED", "Payroll run is locked");
                run.setApprovalStatus("SUBMITTED");
                run.setState("SUBMITTED");
            }
            case "APPROVE" -> {
                run.setApprovalStatus("APPROVED");
                run.setState("APPROVED");
                run.setApprovedByUserId(actor.userId());
                run.setApprovedAt(Instant.now());
                sheets.forEach(s -> { s.setApprovalStatus("APPROVED"); paysheetRepo.save(s); });
            }
            case "REJECT" -> {
                if (run.isLocked()) throw ApiException.conflict("LOCKED", "Cannot reject locked run; use reversal");
                run.setApprovalStatus("REJECTED");
                run.setState("DRAFT");
                run.setRemarks(reason);
                sheets.forEach(s -> { s.setApprovalStatus("REJECTED"); paysheetRepo.save(s); });
            }
            case "LOCK" -> {
                run.setLocked(true);
                run.setState("LOCKED");
                sheets.forEach(s -> { s.setLocked(true); paysheetRepo.save(s); });
            }
            case "PUBLISH" -> {
                if (!"APPROVED".equalsIgnoreCase(run.getApprovalStatus())) {
                    throw ApiException.badRequest("NOT_APPROVED", "Payroll must be approved before publishing slips");
                }
                run.setPublicationStatus("PUBLISHED");
                run.setPublishedAt(Instant.now());
                sheets.forEach(s -> { s.setPublished(true); paysheetRepo.save(s); });
            }
            default -> throw ApiException.badRequest("INVALID_ACTION", "Unknown payroll action: " + action);
        }
        run = runRepo.save(run);
        auditService.record(tenantId, "PAYROLL", action.toUpperCase(), "PAYROLL_RUN", runId.toString(), reason, "{}");
        return run;
    }

    @Transactional
    public PayrollEntities.PayrollRun reverseRun(UUID tenantId, UUID runId, String reason) {
        PayrollEntities.PayrollRun orig = runRepo.findByIdAndTenantId(runId, tenantId)
                .orElseThrow(() -> ApiException.notFound("Payroll run not found"));
        PayrollEntities.PayrollRun rev = new PayrollEntities.PayrollRun();
        rev.setTenantId(tenantId);
        rev.setRunCode("REV-" + orig.getRunCode());
        rev.setRunType("REVERSAL");
        rev.setPeriodYear(orig.getPeriodYear());
        rev.setPeriodMonth(orig.getPeriodMonth());
        rev.setReversedFromRunId(orig.getId());
        rev.setEmployeeCount(orig.getEmployeeCount());
        rev.setTotalGross(orig.getTotalGross().negate());
        rev.setTotalDeductions(orig.getTotalDeductions().negate());
        rev.setTotalNet(orig.getTotalNet().negate());
        rev.setTotalCtc(orig.getTotalCtc().negate());
        rev.setTotalBilling(orig.getTotalBilling().negate());
        rev.setTotalMargin(orig.getTotalMargin().negate());
        rev.setState("REVERSED");
        rev.setApprovalStatus("APPROVED");
        rev.setLocked(true);
        rev.setRemarks(reason);
        rev = runRepo.save(rev);
        auditService.record(tenantId, "PAYROLL", "REVERSE", "PAYROLL_RUN", runId.toString(), reason,
                "{\"reversalRunId\":\"" + rev.getId() + "\"}");
        return rev;
    }

    @Transactional
    public PayrollEntities.PaymentBatch generatePaymentBatch(UUID tenantId, UUID runId, String formatType) {
        PayrollEntities.PayrollRun run = runRepo.findByIdAndTenantId(runId, tenantId)
                .orElseThrow(() -> ApiException.notFound("Payroll run not found"));
        var sheets = paysheetRepo.findByTenantIdAndPayrollRunIdOrderBySerialNoAsc(tenantId, runId);
        BigDecimal total = sheets.stream()
                .map(s -> MaskingUtils.bd(s.getNetSalary()).subtract(MaskingUtils.bd(s.getSalaryHold())))
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        // CRITICAL INVARIANT: Generating a bank payment file must NEVER mark salary paid!
        PayrollEntities.PaymentBatch batch = new PayrollEntities.PaymentBatch();
        batch.setTenantId(tenantId);
        batch.setPayrollRunId(run.getId());
        batch.setBatchCode("BATCH-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase());
        batch.setFormatType(formatType != null ? formatType : "GENERIC_CSV");
        batch.setTotalAmount(total);
        batch.setRecordCount(sheets.size());
        batch.setStatus("GENERATED");
        return batchRepo.save(batch);
    }

    @Transactional
    public PayrollEntities.PaymentBatch confirmPaymentBatch(UUID tenantId, UUID batchId, String utrReference) {
        AuthenticatedUser actor = TenantContext.requireUser();
        var batch = batchRepo.findByIdAndTenantId(batchId, tenantId)
                .orElseThrow(() -> ApiException.notFound("Payment batch not found"));
        batch.setUtrReference(utrReference);
        batch.setStatus("PAID");
        batch.setConfirmedBy(actor.fullName());
        batch.setConfirmedAt(Instant.now());
        batchRepo.save(batch);

        if (batch.getPayrollRunId() != null) {
            var run = runRepo.findByIdAndTenantId(batch.getPayrollRunId(), tenantId).orElse(null);
            if (run != null) {
                run.setPaymentStatus("PAID");
                runRepo.save(run);
                var sheets = paysheetRepo.findByTenantIdAndPayrollRunIdOrderBySerialNoAsc(tenantId, run.getId());
                for (var s : sheets) {
                    s.setPaidAmount(s.getPayableAmount());
                    s.setPaymentStatus("PAID");
                    paysheetRepo.save(s);
                }
            }
        }
        return batch;
    }

    private BigDecimal proration(BigDecimal monthly, BigDecimal eligibleDays, BigDecimal divisor) {
        return MaskingUtils.bd(monthly)
                .multiply(MaskingUtils.bd(eligibleDays))
                .divide(divisor, 2, RoundingMode.HALF_UP);
    }
}
