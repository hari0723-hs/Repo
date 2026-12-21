package com.workpulse.operations;

import com.workpulse.billing.BillingController;
import com.workpulse.common.MaskingUtils;
import com.workpulse.common.TenantContext;
import com.workpulse.customer.CustomerController;
import com.workpulse.employee.EmployeeController;
import com.workpulse.payroll.PayrollEngineService;
import jakarta.persistence.*;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;
import java.util.*;

@RestController
@RequestMapping("/api/v1")
public class OperationsController {

    @Entity @Table(name = "vendors", uniqueConstraints = @UniqueConstraint(columnNames = {"tenant_id", "code"}))
    public static class Vendor {
        @Id private UUID id = UUID.randomUUID();
        @Column(name = "tenant_id", nullable = false) private UUID tenantId;
        @Column(nullable = false) private String code;
        @Column(nullable = false) private String name;
        private String gstin;
        private String pan;
        @Column(name = "contact_name") private String contactName;
        private String phone;
        private String email;
        @Column(name = "zoho_linked") private boolean zohoLinked = false;
        private String status = "ACTIVE";
        public UUID getId() { return id; } public void setId(UUID id) { this.id = id; }
        public UUID getTenantId() { return tenantId; } public void setTenantId(UUID v) { this.tenantId = v; }
        public String getCode() { return code; } public void setCode(String v) { this.code = v; }
        public String getName() { return name; } public void setName(String v) { this.name = v; }
        public String getGstin() { return gstin; } public void setGstin(String v) { this.gstin = v; }
        public String getPan() { return pan; } public void setPan(String v) { this.pan = v; }
        public String getContactName() { return contactName; } public void setContactName(String v) { this.contactName = v; }
        public String getPhone() { return phone; } public void setPhone(String v) { this.phone = v; }
        public String getEmail() { return email; } public void setEmail(String v) { this.email = v; }
        public boolean isZohoLinked() { return zohoLinked; } public void setZohoLinked(boolean v) { this.zohoLinked = v; }
        public String getStatus() { return status; } public void setStatus(String v) { this.status = v; }
    }

    @Entity @Table(name = "inventory_items", uniqueConstraints = @UniqueConstraint(columnNames = {"tenant_id", "item_code"}))
    public static class InventoryItem {
        @Id private UUID id = UUID.randomUUID();
        @Column(name = "tenant_id", nullable = false) private UUID tenantId;
        @Column(name = "item_code", nullable = false) private String itemCode;
        @Column(nullable = false) private String name;
        private String category;
        private String unit = "PCS";
        private String warehouse = "MAIN";
        @Column(name = "opening_qty", precision = 19, scale = 4) private BigDecimal openingQty = BigDecimal.ZERO;
        @Column(name = "closing_qty", precision = 19, scale = 4) private BigDecimal closingQty = BigDecimal.ZERO;
        @Column(name = "unit_rate", precision = 19, scale = 4) private BigDecimal unitRate = BigDecimal.ZERO;
        @Column(name = "min_level", precision = 19, scale = 4) private BigDecimal minLevel = BigDecimal.ZERO;
        private String status = "ACTIVE";
        public UUID getId() { return id; } public void setId(UUID id) { this.id = id; }
        public UUID getTenantId() { return tenantId; } public void setTenantId(UUID v) { this.tenantId = v; }
        public String getItemCode() { return itemCode; } public void setItemCode(String v) { this.itemCode = v; }
        public String getName() { return name; } public void setName(String v) { this.name = v; }
        public String getCategory() { return category; } public void setCategory(String v) { this.category = v; }
        public String getUnit() { return unit; } public void setUnit(String v) { this.unit = v; }
        public String getWarehouse() { return warehouse; } public void setWarehouse(String v) { this.warehouse = v; }
        public BigDecimal getOpeningQty() { return openingQty; } public void setOpeningQty(BigDecimal v) { this.openingQty = v; }
        public BigDecimal getClosingQty() { return closingQty; } public void setClosingQty(BigDecimal v) { this.closingQty = v; }
        public BigDecimal getUnitRate() { return unitRate; } public void setUnitRate(BigDecimal v) { this.unitRate = v; }
        public BigDecimal getMinLevel() { return minLevel; } public void setMinLevel(BigDecimal v) { this.minLevel = v; }
        public String getStatus() { return status; } public void setStatus(String v) { this.status = v; }
    }

    @Entity @Table(name = "extras_items")
    public static class ExtrasItem {
        @Id private UUID id = UUID.randomUUID();
        @Column(name = "tenant_id", nullable = false) private UUID tenantId;
        @Column(name = "module_type", nullable = false) private String moduleType;
        @Column(nullable = false) private String title;
        @Column(columnDefinition = "TEXT") private String description;
        private String priority = "MEDIUM";
        @Column(name = "due_date") private LocalDate dueDate;
        private String status = "OPEN";
        public UUID getId() { return id; } public void setId(UUID id) { this.id = id; }
        public UUID getTenantId() { return tenantId; } public void setTenantId(UUID v) { this.tenantId = v; }
        public String getModuleType() { return moduleType; } public void setModuleType(String v) { this.moduleType = v; }
        public String getTitle() { return title; } public void setTitle(String v) { this.title = v; }
        public String getDescription() { return description; } public void setDescription(String v) { this.description = v; }
        public String getPriority() { return priority; } public void setPriority(String v) { this.priority = v; }
        public LocalDate getDueDate() { return dueDate; } public void setDueDate(LocalDate v) { this.dueDate = v; }
        public String getStatus() { return status; } public void setStatus(String v) { this.status = v; }
    }

    public interface VendorRepo extends JpaRepository<Vendor, UUID> {
        List<Vendor> findByTenantIdOrderByNameAsc(UUID tenantId);
    }
    public interface InventoryRepo extends JpaRepository<InventoryItem, UUID> {
        List<InventoryItem> findByTenantIdOrderByNameAsc(UUID tenantId);
    }
    public interface ExtrasRepo extends JpaRepository<ExtrasItem, UUID> {
        List<ExtrasItem> findByTenantIdOrderByTitleAsc(UUID tenantId);
    }

    private final VendorRepo vendorRepo;
    private final InventoryRepo inventoryRepo;
    private final ExtrasRepo extrasRepo;
    private final EmployeeController.EmployeeRepo empRepo;
    private final CustomerController.ClientRepo clientRepo;
    private final PayrollEngineService.RunRepo runRepo;
    private final BillingController.InvoiceRepo invoiceRepo;

    public OperationsController(VendorRepo vendorRepo, InventoryRepo inventoryRepo, ExtrasRepo extrasRepo,
                                EmployeeController.EmployeeRepo empRepo, CustomerController.ClientRepo clientRepo,
                                PayrollEngineService.RunRepo runRepo, BillingController.InvoiceRepo invoiceRepo) {
        this.vendorRepo = vendorRepo;
        this.inventoryRepo = inventoryRepo;
        this.extrasRepo = extrasRepo;
        this.empRepo = empRepo;
        this.clientRepo = clientRepo;
        this.runRepo = runRepo;
        this.invoiceRepo = invoiceRepo;
    }

    @GetMapping("/dashboard")
    public Map<String, Object> dashboard() {
        UUID tenantId = TenantContext.requireTenantId();
        var emps = empRepo.findByTenantIdOrderByEmployeeCodeAsc(tenantId);
        var clients = clientRepo.findByTenantIdOrderByNameAsc(tenantId);
        var runs = runRepo.findByTenantIdOrderByPeriodYearDescPeriodMonthDescCreatedAtDesc(tenantId);
        var invoices = invoiceRepo.findByTenantIdOrderByInvoiceDateDesc(tenantId);

        long activeEmps = emps.stream().filter(e -> "ACTIVE".equalsIgnoreCase(e.getStatus())).count();
        long missingUan = emps.stream().filter(e -> e.getUan() == null || e.getUan().isBlank()).count();
        long missingBankVerify = emps.stream().filter(e -> !e.isBankVerified()).count();
        long missingKyc = emps.stream().filter(e -> !e.isKycVerified()).count();
        BigDecimal totalGross = runs.stream().map(r -> MaskingUtils.bd(r.getTotalGross())).reduce(BigDecimal.ZERO, BigDecimal::add);
        BigDecimal totalCtc = runs.stream().map(r -> MaskingUtils.bd(r.getTotalCtc())).reduce(BigDecimal.ZERO, BigDecimal::add);
        BigDecimal totalMargin = runs.stream().map(r -> MaskingUtils.bd(r.getTotalMargin())).reduce(BigDecimal.ZERO, BigDecimal::add);
        BigDecimal invoiced = invoices.stream().map(i -> MaskingUtils.bd(i.getTotalAmount())).reduce(BigDecimal.ZERO, BigDecimal::add);
        BigDecimal outstanding = invoices.stream().map(i -> MaskingUtils.bd(i.getOutstandingAmount())).reduce(BigDecimal.ZERO, BigDecimal::add);

        return Map.of(
                "refreshedAt", Instant.now().toString(),
                "employees", Map.of("total", emps.size(), "active", activeEmps, "missingUan", missingUan, "pendingKyc", missingKyc, "pendingBankVerify", missingBankVerify),
                "clients", Map.of("total", clients.size(), "active", clients.stream().filter(c -> "ACTIVE".equalsIgnoreCase(c.getStatus())).count()),
                "payroll", Map.of("runs", runs.size(), "totalGross", totalGross.toPlainString(), "totalCtc", totalCtc.toPlainString(), "totalMargin", totalMargin.toPlainString()),
                "billing", Map.of("invoices", invoices.size(), "totalValue", invoiced.toPlainString(), "outstanding", outstanding.toPlainString())
        );
    }

    @GetMapping("/reports/catalog")
    public List<Map<String, Object>> reportCatalog() {
        return List.of(
                Map.of("id", "PAY-01", "name", "Payslip", "variants", List.of("Standard", "General", "Compliance", "Combined")),
                Map.of("id", "PAY-02", "name", "Wage Register", "variants", List.of("Wage", "Cost", "Deductions", "Invoice", "Designation Grouped")),
                Map.of("id", "PAY-03", "name", "Salary Register", "variants", List.of("Standard", "General")),
                Map.of("id", "PAY-04", "name", "EPF Summary", "variants", List.of("Summary", "ECR Report", "EPF Register", "ECR File", "Register PDF")),
                Map.of("id", "PAY-05", "name", "ESI Summary", "variants", List.of("Summary", "Report", "Register")),
                Map.of("id", "PAY-06", "name", "Combined Statutory", "variants", List.of("PF & ESI Statement")),
                Map.of("id", "PAY-07", "name", "Professional Tax Summary", "variants", List.of("Register PDF")),
                Map.of("id", "PAY-08", "name", "Labour Welfare Fund Summary", "variants", List.of("Summary", "Report")),
                Map.of("id", "PAY-09", "name", "Consolidated Reports", "variants", List.of("Client", "Employee", "Combined", "Cost")),
                Map.of("id", "PAY-10", "name", "Consolidated Unpaid", "variants", List.of("Client", "Employee", "Salary")),
                Map.of("id", "PAY-11", "name", "Unpaid Payment", "variants", List.of("Monthly")),
                Map.of("id", "PAY-12", "name", "Completed Payment", "variants", List.of("Confirmed Transactions")),
                Map.of("id", "PAY-13", "name", "Paysheet Benefits", "variants", List.of("Client", "Employee", "Bonus Supporting")),
                Map.of("id", "PAY-14", "name", "Duty Summary", "variants", List.of("Client", "Employee", "Consolidated")),
                Map.of("id", "PAY-15", "name", "Wages and Muster Roll", "variants", List.of("Form B", "Form T", "Excel", "PDF")),
                Map.of("id", "PAY-16", "name", "Compliance Reports", "variants", List.of("State Multi-Select")),
                Map.of("id", "PAY-17", "name", "Bank Statements", "variants", List.of("Agency Bank Batch")),
                Map.of("id", "PAY-18", "name", "Salary Hold", "variants", List.of("Held Register"))
        );
    }

    @GetMapping("/vendors")
    public List<Vendor> listVendors() { return vendorRepo.findByTenantIdOrderByNameAsc(TenantContext.requireTenantId()); }

    @PostMapping("/vendors")
    @Transactional
    public Vendor createVendor(@RequestBody Vendor v) {
        v.setId(UUID.randomUUID());
        v.setTenantId(TenantContext.requireTenantId());
        return vendorRepo.save(v);
    }

    @GetMapping("/inventory")
    public List<InventoryItem> listInventory() { return inventoryRepo.findByTenantIdOrderByNameAsc(TenantContext.requireTenantId()); }

    @PostMapping("/inventory")
    @Transactional
    public InventoryItem createInventory(@RequestBody InventoryItem i) {
        i.setId(UUID.randomUUID());
        i.setTenantId(TenantContext.requireTenantId());
        i.setClosingQty(i.getOpeningQty());
        return inventoryRepo.save(i);
    }

    @GetMapping("/extras")
    public List<ExtrasItem> listExtras() { return extrasRepo.findByTenantIdOrderByTitleAsc(TenantContext.requireTenantId()); }

    @PostMapping("/extras")
    @Transactional
    public ExtrasItem createExtras(@RequestBody ExtrasItem x) {
        x.setId(UUID.randomUUID());
        x.setTenantId(TenantContext.requireTenantId());
        return extrasRepo.save(x);
    }

    @GetMapping("/integrations")
    public List<Map<String, Object>> integrations() {
        String[] providers = {"SMTP/Resend", "SMS Gateway", "WhatsApp Business", "Firebase Push", "Maps/Geofence",
                "Biometric Sync", "KYC Verification", "Bank Verification", "Banking API", "GST/E-Invoice",
                "Tally/Zoho Sync", "S3/MinIO Storage", "Gemini AI", "OpenAI"};
        List<Map<String, Object>> out = new ArrayList<>();
        for (String p : providers) {
            out.add(Map.of(
                    "provider", p,
                    "state", "UNAVAILABLE",
                    "configured", false,
                    "setupHint", "Configure credentials via .env / secret manager. Core workflows operate offline."
            ));
        }
        return out;
    }

    @PostMapping("/ai/query")
    public Map<String, Object> aiReadOnlyQuery(@RequestBody Map<String, String> body) {
        UUID tenantId = TenantContext.requireTenantId();
        String q = String.valueOf(body.getOrDefault("prompt", "")).toLowerCase();
        var emps = empRepo.findByTenantIdOrderByEmployeeCodeAsc(tenantId);
        var runs = runRepo.findByTenantIdOrderByPeriodYearDescPeriodMonthDescCreatedAtDesc(tenantId);
        String answer;
        if (q.contains("uan") || q.contains("missing")) {
            long cnt = emps.stream().filter(e -> e.getUan() == null || e.getUan().isBlank()).count();
            answer = "Read-only summary: " + cnt + " employee(s) currently have a missing UAN. Sensitive IDs are redacted.";
        } else if (q.contains("margin") || q.contains("payroll")) {
            BigDecimal margin = runs.stream().map(r -> MaskingUtils.bd(r.getTotalMargin())).reduce(BigDecimal.ZERO, BigDecimal::add);
            answer = "Read-only summary across " + runs.size() + " payroll run(s): aggregate direct margin is " + margin.toPlainString() + ". AI never modifies salary math or approves runs.";
        } else {
            answer = "Read-only tenant snapshot: " + emps.size() + " employee(s), " + runs.size() + " payroll run(s). Ask about missing UAN, pending work, or payroll margin.";
        }
        return Map.of("mode", "READ_ONLY_LOCAL_SAFE", "answer", answer, "piiRedacted", true, "externalLlmCalled", false);
    }
}
