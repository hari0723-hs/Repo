package com.workpulse.billing;

import com.workpulse.common.ApiException;
import com.workpulse.common.AuditService;
import com.workpulse.common.MaskingUtils;
import com.workpulse.common.TenantContext;
import com.workpulse.payroll.PayrollEngineService;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.util.*;

@RestController
@RequestMapping("/api/v1")
public class BillingController {

    public interface InvoiceRepo extends JpaRepository<BillingEntities.Invoice, UUID> {
        List<BillingEntities.Invoice> findByTenantIdOrderByInvoiceDateDesc(UUID tenantId);
        Optional<BillingEntities.Invoice> findByIdAndTenantId(UUID id, UUID tenantId);
    }
    public interface LineRepo extends JpaRepository<BillingEntities.InvoiceLine, UUID> {
        List<BillingEntities.InvoiceLine> findByTenantIdAndInvoiceIdOrderBySerialNoAsc(UUID tenantId, UUID invoiceId);
    }
    public interface ReceiptRepo extends JpaRepository<BillingEntities.CustomerReceipt, UUID> {
        List<BillingEntities.CustomerReceipt> findByTenantIdOrderByReceiptDateDesc(UUID tenantId);
    }
    public interface LedgerRepo extends JpaRepository<BillingEntities.LedgerAccount, UUID> {
        List<BillingEntities.LedgerAccount> findByTenantIdOrderByCodeAsc(UUID tenantId);
    }
    public interface JournalRepo extends JpaRepository<BillingEntities.JournalEntry, UUID> {
        List<BillingEntities.JournalEntry> findByTenantIdOrderByEntryDateDesc(UUID tenantId);
    }

    private final InvoiceRepo invoiceRepo;
    private final LineRepo lineRepo;
    private final ReceiptRepo receiptRepo;
    private final LedgerRepo ledgerRepo;
    private final JournalRepo journalRepo;
    private final PayrollEngineService.PaysheetRepo paysheetRepo;
    private final AuditService auditService;

    public BillingController(InvoiceRepo invoiceRepo, LineRepo lineRepo, ReceiptRepo receiptRepo,
                             LedgerRepo ledgerRepo, JournalRepo journalRepo,
                             PayrollEngineService.PaysheetRepo paysheetRepo, AuditService auditService) {
        this.invoiceRepo = invoiceRepo;
        this.lineRepo = lineRepo;
        this.receiptRepo = receiptRepo;
        this.ledgerRepo = ledgerRepo;
        this.journalRepo = journalRepo;
        this.paysheetRepo = paysheetRepo;
        this.auditService = auditService;
    }

    public record InvoiceReq(UUID clientId, int year, int month, BigDecimal gstRate, boolean interState, String invoiceNumber) {}

    @GetMapping("/invoices")
    public List<BillingEntities.Invoice> listInvoices() {
        return invoiceRepo.findByTenantIdOrderByInvoiceDateDesc(TenantContext.requireTenantId());
    }

    @GetMapping("/invoices/{id}")
    public Map<String, Object> getInvoice(@PathVariable UUID id) {
        UUID tenantId = TenantContext.requireTenantId();
        var inv = invoiceRepo.findByIdAndTenantId(id, tenantId).orElseThrow(() -> ApiException.notFound("Invoice not found"));
        return Map.of("invoice", inv, "lines", lineRepo.findByTenantIdAndInvoiceIdOrderBySerialNoAsc(tenantId, id));
    }

    @PostMapping("/invoices/preview")
    public Map<String, Object> previewInvoice(@RequestBody InvoiceReq req) {
        UUID tenantId = TenantContext.requireTenantId();
        var sheets = paysheetRepo.findByTenantIdAndPeriodYearAndPeriodMonth(tenantId, req.year(), req.month()).stream()
                .filter(s -> req.clientId() == null || req.clientId().equals(s.getClientId()))
                .filter(s -> s.getClientId() != null)
                .toList();
        BigDecimal taxable = sheets.stream().map(s -> MaskingUtils.bd(s.getBillingAmount())).reduce(BigDecimal.ZERO, BigDecimal::add);
        BigDecimal rate = req.gstRate() != null ? req.gstRate() : BigDecimal.valueOf(18);
        BigDecimal totalTax = taxable.multiply(rate).divide(BigDecimal.valueOf(100), 2, RoundingMode.HALF_UP);
        BigDecimal grand = taxable.add(totalTax);
        return Map.of(
                "lineCount", sheets.size(),
                "taxableValue", taxable.toPlainString(),
                "gstRate", rate.toPlainString(),
                "taxAmount", totalTax.toPlainString(),
                "totalAmount", grand.toPlainString(),
                "interState", req.interState()
        );
    }

    @PostMapping("/invoices/generate")
    @Transactional
    public BillingEntities.Invoice generateInvoice(@RequestBody InvoiceReq req) {
        UUID tenantId = TenantContext.requireTenantId();
        var sheets = paysheetRepo.findByTenantIdAndPeriodYearAndPeriodMonth(tenantId, req.year(), req.month()).stream()
                .filter(s -> req.clientId() == null || req.clientId().equals(s.getClientId()))
                .filter(s -> s.getClientId() != null)
                .toList();
        if (sheets.isEmpty()) {
            throw ApiException.badRequest("NO_BILLABLE_LINES", "No billable client paysheets found for period");
        }
        String num = req.invoiceNumber() != null && !req.invoiceNumber().isBlank()
                ? req.invoiceNumber().trim().toUpperCase()
                : "INV-" + req.year() + String.format("%02d", req.month()) + "-" + UUID.randomUUID().toString().substring(0, 6).toUpperCase();

        BigDecimal rate = req.gstRate() != null ? req.gstRate() : BigDecimal.valueOf(18);
        BigDecimal subtotal = BigDecimal.ZERO;
        for (var s : sheets) subtotal = subtotal.add(MaskingUtils.bd(s.getBillingAmount()));
        subtotal = subtotal.setScale(2, RoundingMode.HALF_UP);
        BigDecimal tax = subtotal.multiply(rate).divide(BigDecimal.valueOf(100), 2, RoundingMode.HALF_UP);

        var inv = new BillingEntities.Invoice();
        inv.setTenantId(tenantId);
        inv.setClientId(req.clientId());
        inv.setInvoiceNumber(num);
        inv.setInvoiceDate(LocalDate.now());
        inv.setDueDate(LocalDate.now().plusDays(30));
        inv.setPeriodYear(req.year());
        inv.setPeriodMonth(req.month());
        inv.setSubtotal(subtotal);
        inv.setTaxableValue(subtotal);
        if (req.interState()) {
            inv.setIgstAmount(tax);
        } else {
            inv.setCgstAmount(tax.divide(BigDecimal.valueOf(2), 2, RoundingMode.HALF_UP));
            inv.setSgstAmount(tax.subtract(inv.getCgstAmount()));
        }
        inv.setTotalAmount(subtotal.add(tax));
        inv.setOutstandingAmount(inv.getTotalAmount());
        inv.setStatus("DRAFT");
        inv.setApprovalStatus("PENDING_APPROVAL");
        inv = invoiceRepo.save(inv);

        int serial = 1;
        for (var s : sheets) {
            var line = new BillingEntities.InvoiceLine();
            line.setTenantId(tenantId);
            line.setInvoiceId(inv.getId());
            line.setSerialNo(serial++);
            line.setDesignation(s.getDesignation());
            line.setDescription(s.getEmployeeName() + " (" + s.getEmployeeCode() + ")");
            line.setBillableDays(s.getBillableDays());
            line.setOtHours(s.getOtHours());
            line.setGrossAmount(s.getBillingAmount());
            line.setTaxableAmount(s.getBillingAmount());
            BigDecimal lineTax = s.getBillingAmount().multiply(rate).divide(BigDecimal.valueOf(100), 2, RoundingMode.HALF_UP);
            line.setTaxAmount(lineTax);
            line.setLineTotal(s.getBillingAmount().add(lineTax));
            lineRepo.save(line);
        }
        auditService.record(tenantId, "BILLING", "GENERATE_INVOICE", "INVOICE", inv.getId().toString(), "Invoice generated", "{}");
        return inv;
    }

    @PostMapping("/invoices/{id}/approve")
    @Transactional
    public BillingEntities.Invoice approveInvoice(@PathVariable UUID id) {
        UUID tenantId = TenantContext.requireTenantId();
        var inv = invoiceRepo.findByIdAndTenantId(id, tenantId).orElseThrow(() -> ApiException.notFound("Invoice not found"));
        inv.setStatus("ISSUED");
        inv.setApprovalStatus("APPROVED");
        auditService.record(tenantId, "BILLING", "APPROVE_INVOICE", "INVOICE", id.toString(), "Invoice approved", "{}");
        return invoiceRepo.save(inv);
    }

    public record ReceiptReq(UUID clientId, UUID invoiceId, String receiptNumber, BigDecimal amountReceived, BigDecimal tdsAmount, String utrNumber) {}

    @GetMapping("/receipts")
    public List<BillingEntities.CustomerReceipt> listReceipts() {
        return receiptRepo.findByTenantIdOrderByReceiptDateDesc(TenantContext.requireTenantId());
    }

    @PostMapping("/receipts")
    @Transactional
    public BillingEntities.CustomerReceipt createReceipt(@RequestBody ReceiptReq req) {
        UUID tenantId = TenantContext.requireTenantId();
        var r = new BillingEntities.CustomerReceipt();
        r.setTenantId(tenantId);
        r.setClientId(req.clientId());
        r.setReceiptNumber(req.receiptNumber() != null ? req.receiptNumber() : "RCP-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase());
        r.setAmountReceived(MaskingUtils.bd(req.amountReceived()));
        r.setTdsAmount(MaskingUtils.bd(req.tdsAmount()));
        r.setUtrNumber(req.utrNumber());
        r = receiptRepo.save(r);

        if (req.invoiceId() != null) {
            var inv = invoiceRepo.findByIdAndTenantId(req.invoiceId(), tenantId).orElseThrow(() -> ApiException.notFound("Invoice not found"));
            BigDecimal settled = MaskingUtils.bd(req.amountReceived()).add(MaskingUtils.bd(req.tdsAmount()));
            inv.setReceivedAmount(MaskingUtils.bd(inv.getReceivedAmount()).add(MaskingUtils.bd(req.amountReceived())));
            inv.setTdsDeducted(MaskingUtils.bd(inv.getTdsDeducted()).add(MaskingUtils.bd(req.tdsAmount())));
            inv.setOutstandingAmount(inv.getTotalAmount().subtract(inv.getReceivedAmount()).subtract(inv.getTdsDeducted()).max(BigDecimal.ZERO));
            inv.setStatus(inv.getOutstandingAmount().compareTo(BigDecimal.ZERO) == 0 ? "PAID" : "PARTIAL");
            invoiceRepo.save(inv);
        }
        return r;
    }

    @GetMapping("/profitability")
    public Map<String, Object> profitability(@RequestParam int year, @RequestParam int month) {
        UUID tenantId = TenantContext.requireTenantId();
        var sheets = paysheetRepo.findByTenantIdAndPeriodYearAndPeriodMonth(tenantId, year, month);
        BigDecimal totalCost = sheets.stream().map(s -> MaskingUtils.bd(s.getTotalCtc())).reduce(BigDecimal.ZERO, BigDecimal::add);
        BigDecimal totalRevenue = sheets.stream().map(s -> MaskingUtils.bd(s.getBillingAmount())).reduce(BigDecimal.ZERO, BigDecimal::add);
        BigDecimal margin = totalRevenue.subtract(totalCost);
        BigDecimal marginPct = totalRevenue.compareTo(BigDecimal.ZERO) > 0
                ? margin.multiply(BigDecimal.valueOf(100)).divide(totalRevenue, 2, RoundingMode.HALF_UP)
                : BigDecimal.ZERO;
        return Map.of(
                "period", year + "-" + String.format("%02d", month),
                "headcount", sheets.size(),
                "totalCost", totalCost.toPlainString(),
                "totalRevenueExclTax", totalRevenue.toPlainString(),
                "directMargin", margin.toPlainString(),
                "marginPercent", marginPct.toPlainString()
        );
    }

    @GetMapping("/accounting/ledgers")
    public List<BillingEntities.LedgerAccount> listLedgers() {
        return ledgerRepo.findByTenantIdOrderByCodeAsc(TenantContext.requireTenantId());
    }

    @GetMapping("/accounting/journals")
    public List<BillingEntities.JournalEntry> listJournals() {
        return journalRepo.findByTenantIdOrderByEntryDateDesc(TenantContext.requireTenantId());
    }

    @PostMapping("/accounting/journals")
    @Transactional
    public BillingEntities.JournalEntry postJournal(@RequestBody BillingEntities.JournalEntry j) {
        if (MaskingUtils.bd(j.getTotalDebit()).compareTo(MaskingUtils.bd(j.getTotalCredit())) != 0) {
            throw ApiException.badRequest("UNBALANCED_JOURNAL", "Debit total must equal Credit total");
        }
        j.setId(UUID.randomUUID());
        j.setTenantId(TenantContext.requireTenantId());
        return journalRepo.save(j);
    }
}
