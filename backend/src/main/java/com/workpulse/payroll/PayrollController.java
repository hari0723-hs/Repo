package com.workpulse.payroll;

import com.workpulse.common.ApiException;
import com.workpulse.common.SafeExpressionEvaluator;
import com.workpulse.common.TenantContext;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.*;

@RestController
@RequestMapping("/api/v1")
public class PayrollController {

    private final PayrollEngineService service;
    private final PayrollEngineService.RunRepo runRepo;
    private final PayrollEngineService.PaysheetRepo paysheetRepo;
    private final PayrollEngineService.BatchRepo batchRepo;

    public PayrollController(PayrollEngineService service,
                             PayrollEngineService.RunRepo runRepo,
                             PayrollEngineService.PaysheetRepo paysheetRepo,
                             PayrollEngineService.BatchRepo batchRepo) {
        this.service = service;
        this.runRepo = runRepo;
        this.paysheetRepo = paysheetRepo;
        this.batchRepo = batchRepo;
    }

    public record CalcReq(int year, int month, UUID clientId, String runType, String runCode, String remarks) {}
    public record ActionReq(String reason) {}
    public record FormulaPreviewReq(String expression, Map<String, BigDecimal> variables) {}
    public record HoldReq(BigDecimal holdAmount, String remarks) {}

    @GetMapping("/payroll/runs")
    public List<PayrollEntities.PayrollRun> listRuns() {
        return runRepo.findByTenantIdOrderByPeriodYearDescPeriodMonthDescCreatedAtDesc(TenantContext.requireTenantId());
    }

    @GetMapping("/payroll/runs/{id}")
    public Map<String, Object> getRun(@PathVariable UUID id) {
        UUID tenantId = TenantContext.requireTenantId();
        var run = runRepo.findByIdAndTenantId(id, tenantId).orElseThrow(() -> ApiException.notFound("Payroll run not found"));
        var sheets = paysheetRepo.findByTenantIdAndPayrollRunIdOrderBySerialNoAsc(tenantId, id);
        return Map.of("run", run, "paysheets", sheets);
    }

    @PostMapping("/payroll/validate")
    public Map<String, Object> validate(@RequestBody CalcReq req) {
        return service.validateRun(TenantContext.requireTenantId(), req.year(), req.month(), req.clientId());
    }

    @PostMapping("/payroll/calculate")
    public PayrollEntities.PayrollRun calculate(@RequestBody CalcReq req) {
        return service.calculateRun(TenantContext.requireTenantId(), req.year(), req.month(),
                req.clientId(), req.runType(), req.runCode(), req.remarks());
    }

    @PostMapping("/payroll/{id}/submit")
    public PayrollEntities.PayrollRun submit(@PathVariable UUID id) {
        return service.transition(TenantContext.requireTenantId(), id, "SUBMIT", "Submitted for approval");
    }

    @PostMapping("/payroll/{id}/approve")
    public PayrollEntities.PayrollRun approve(@PathVariable UUID id) {
        return service.transition(TenantContext.requireTenantId(), id, "APPROVE", "Approved");
    }

    @PostMapping("/payroll/{id}/reject")
    public PayrollEntities.PayrollRun reject(@PathVariable UUID id, @RequestBody(required = false) ActionReq req) {
        return service.transition(TenantContext.requireTenantId(), id, "REJECT", req != null ? req.reason() : "Rejected");
    }

    @PostMapping("/payroll/{id}/lock")
    public PayrollEntities.PayrollRun lock(@PathVariable UUID id) {
        return service.transition(TenantContext.requireTenantId(), id, "LOCK", "Locked payroll snapshot");
    }

    @PostMapping("/payroll/{id}/publish")
    public PayrollEntities.PayrollRun publish(@PathVariable UUID id) {
        return service.transition(TenantContext.requireTenantId(), id, "PUBLISH", "Published payslips");
    }

    @PostMapping("/payroll/{id}/reverse")
    public PayrollEntities.PayrollRun reverse(@PathVariable UUID id, @RequestBody(required = false) ActionReq req) {
        return service.reverseRun(TenantContext.requireTenantId(), id, req != null ? req.reason() : "Reversal");
    }

    @GetMapping("/payroll/{id}/comparison")
    public Map<String, Object> comparison(@PathVariable UUID id) {
        UUID tenantId = TenantContext.requireTenantId();
        var run = runRepo.findByIdAndTenantId(id, tenantId).orElseThrow(() -> ApiException.notFound("Run not found"));
        return Map.of(
                "runCode", run.getRunCode(),
                "totalCtc", run.getTotalCtc().toPlainString(),
                "totalBilling", run.getTotalBilling().toPlainString(),
                "totalMargin", run.getTotalMargin().toPlainString(),
                "employeeCount", run.getEmployeeCount()
        );
    }

    @GetMapping("/paysheets/{id}/breakdown")
    public Map<String, Object> breakdown(@PathVariable UUID id) {
        var ps = paysheetRepo.findByIdAndTenantId(id, TenantContext.requireTenantId())
                .orElseThrow(() -> ApiException.notFound("Paysheet not found"));
        return Map.of("paysheet", ps, "trace", ps.getCalculationTraceJson());
    }

    @PostMapping("/paysheets/{id}/hold")
    @Transactional
    public PayrollEntities.Paysheet hold(@PathVariable UUID id, @RequestBody HoldReq req) {
        var ps = paysheetRepo.findByIdAndTenantId(id, TenantContext.requireTenantId())
                .orElseThrow(() -> ApiException.notFound("Paysheet not found"));
        BigDecimal hold = req.holdAmount() != null ? req.holdAmount() : BigDecimal.ZERO;
        ps.setSalaryHold(hold);
        ps.setPayableAmount(ps.getNetSalary().subtract(hold).max(BigDecimal.ZERO));
        ps.setRemarks(req.remarks());
        return paysheetRepo.save(ps);
    }

    @PostMapping("/payroll/formula/preview")
    public Map<String, Object> previewFormula(@RequestBody FormulaPreviewReq req) {
        BigDecimal value = SafeExpressionEvaluator.evaluate(req.expression(), req.variables());
        return Map.of(
                "expression", req.expression(),
                "references", SafeExpressionEvaluator.extractReferences(req.expression()),
                "result", value.toPlainString()
        );
    }

    @GetMapping("/payroll/payment-batches")
    public List<PayrollEntities.PaymentBatch> listBatches() {
        return batchRepo.findByTenantIdOrderByCreatedAtDesc(TenantContext.requireTenantId());
    }

    @PostMapping("/payroll/{id}/payment-batch")
    public PayrollEntities.PaymentBatch createBatch(@PathVariable UUID id, @RequestParam(defaultValue = "GENERIC_CSV") String format) {
        return service.generatePaymentBatch(TenantContext.requireTenantId(), id, format);
    }

    @PostMapping("/payroll/payment-batches/{batchId}/confirm")
    public PayrollEntities.PaymentBatch confirmBatch(@PathVariable UUID batchId, @RequestParam String utr) {
        return service.confirmPaymentBatch(TenantContext.requireTenantId(), batchId, utr);
    }
}
