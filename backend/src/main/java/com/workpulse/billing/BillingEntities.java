package com.workpulse.billing;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;
import java.util.UUID;

public final class BillingEntities {
    private BillingEntities() {}

    @Entity @Table(name = "invoices", uniqueConstraints = @UniqueConstraint(columnNames = {"tenant_id", "invoice_number"}))
    public static class Invoice {
        @Id private UUID id = UUID.randomUUID();
        @Column(name = "tenant_id", nullable = false) private UUID tenantId;
        @Column(name = "client_id") private UUID clientId;
        @Column(name = "contract_id") private UUID contractId;
        @Column(name = "invoice_number", nullable = false) private String invoiceNumber;
        @Column(name = "invoice_type") private String invoiceType = "TAX_INVOICE";
        @Column(name = "invoice_date", nullable = false) private LocalDate invoiceDate = LocalDate.now();
        @Column(name = "due_date") private LocalDate dueDate;
        @Column(name = "financial_year") private String financialYear;
        @Column(name = "period_year", nullable = false) private int periodYear;
        @Column(name = "period_month", nullable = false) private int periodMonth;
        private String currency = "INR";
        @Column(name = "place_of_supply") private String placeOfSupply;
        @Column(precision = 19, scale = 4) private BigDecimal subtotal = BigDecimal.ZERO;
        @Column(name = "service_charges", precision = 19, scale = 4) private BigDecimal serviceCharges = BigDecimal.ZERO;
        @Column(name = "discount_amount", precision = 19, scale = 4) private BigDecimal discountAmount = BigDecimal.ZERO;
        @Column(name = "taxable_value", precision = 19, scale = 4) private BigDecimal taxableValue = BigDecimal.ZERO;
        @Column(name = "cgst_amount", precision = 19, scale = 4) private BigDecimal cgstAmount = BigDecimal.ZERO;
        @Column(name = "sgst_amount", precision = 19, scale = 4) private BigDecimal sgstAmount = BigDecimal.ZERO;
        @Column(name = "igst_amount", precision = 19, scale = 4) private BigDecimal igstAmount = BigDecimal.ZERO;
        @Column(name = "total_amount", precision = 19, scale = 4) private BigDecimal totalAmount = BigDecimal.ZERO;
        @Column(name = "received_amount", precision = 19, scale = 4) private BigDecimal receivedAmount = BigDecimal.ZERO;
        @Column(name = "tds_deducted", precision = 19, scale = 4) private BigDecimal tdsDeducted = BigDecimal.ZERO;
        @Column(name = "outstanding_amount", precision = 19, scale = 4) private BigDecimal outstandingAmount = BigDecimal.ZERO;
        private String irn;
        @Column(name = "ack_no") private String ackNo;
        @Column(nullable = false) private String status = "DRAFT";
        @Column(name = "approval_status", nullable = false) private String approvalStatus = "DRAFT";
        private String remarks;
        @Column(name = "created_at", nullable = false) private Instant createdAt = Instant.now();
        @Version private Long version = 0L;

        public UUID getId() { return id; } public void setId(UUID id) { this.id = id; }
        public UUID getTenantId() { return tenantId; } public void setTenantId(UUID v) { this.tenantId = v; }
        public UUID getClientId() { return clientId; } public void setClientId(UUID v) { this.clientId = v; }
        public UUID getContractId() { return contractId; } public void setContractId(UUID v) { this.contractId = v; }
        public String getInvoiceNumber() { return invoiceNumber; } public void setInvoiceNumber(String v) { this.invoiceNumber = v; }
        public String getInvoiceType() { return invoiceType; } public void setInvoiceType(String v) { this.invoiceType = v; }
        public LocalDate getInvoiceDate() { return invoiceDate; } public void setInvoiceDate(LocalDate v) { this.invoiceDate = v; }
        public LocalDate getDueDate() { return dueDate; } public void setDueDate(LocalDate v) { this.dueDate = v; }
        public String getFinancialYear() { return financialYear; } public void setFinancialYear(String v) { this.financialYear = v; }
        public int getPeriodYear() { return periodYear; } public void setPeriodYear(int v) { this.periodYear = v; }
        public int getPeriodMonth() { return periodMonth; } public void setPeriodMonth(int v) { this.periodMonth = v; }
        public String getCurrency() { return currency; } public void setCurrency(String v) { this.currency = v; }
        public String getPlaceOfSupply() { return placeOfSupply; } public void setPlaceOfSupply(String v) { this.placeOfSupply = v; }
        public BigDecimal getSubtotal() { return subtotal; } public void setSubtotal(BigDecimal v) { this.subtotal = v; }
        public BigDecimal getServiceCharges() { return serviceCharges; } public void setServiceCharges(BigDecimal v) { this.serviceCharges = v; }
        public BigDecimal getDiscountAmount() { return discountAmount; } public void setDiscountAmount(BigDecimal v) { this.discountAmount = v; }
        public BigDecimal getTaxableValue() { return taxableValue; } public void setTaxableValue(BigDecimal v) { this.taxableValue = v; }
        public BigDecimal getCgstAmount() { return cgstAmount; } public void setCgstAmount(BigDecimal v) { this.cgstAmount = v; }
        public BigDecimal getSgstAmount() { return sgstAmount; } public void setSgstAmount(BigDecimal v) { this.sgstAmount = v; }
        public BigDecimal getIgstAmount() { return igstAmount; } public void setIgstAmount(BigDecimal v) { this.igstAmount = v; }
        public BigDecimal getTotalAmount() { return totalAmount; } public void setTotalAmount(BigDecimal v) { this.totalAmount = v; }
        public BigDecimal getReceivedAmount() { return receivedAmount; } public void setReceivedAmount(BigDecimal v) { this.receivedAmount = v; }
        public BigDecimal getTdsDeducted() { return tdsDeducted; } public void setTdsDeducted(BigDecimal v) { this.tdsDeducted = v; }
        public BigDecimal getOutstandingAmount() { return outstandingAmount; } public void setOutstandingAmount(BigDecimal v) { this.outstandingAmount = v; }
        public String getIrn() { return irn; } public void setIrn(String v) { this.irn = v; }
        public String getAckNo() { return ackNo; } public void setAckNo(String v) { this.ackNo = v; }
        public String getStatus() { return status; } public void setStatus(String v) { this.status = v; }
        public String getApprovalStatus() { return approvalStatus; } public void setApprovalStatus(String v) { this.approvalStatus = v; }
        public String getRemarks() { return remarks; } public void setRemarks(String v) { this.remarks = v; }
    }

    @Entity @Table(name = "invoice_lines")
    public static class InvoiceLine {
        @Id private UUID id = UUID.randomUUID();
        @Column(name = "tenant_id", nullable = false) private UUID tenantId;
        @Column(name = "invoice_id", nullable = false) private UUID invoiceId;
        @Column(name = "serial_no") private int serialNo = 1;
        private String designation;
        @Column(name = "item_code") private String itemCode;
        private String description;
        @Column(name = "hsn_sac") private String hsnSac = "998519";
        @Column(name = "billable_days", precision = 10, scale = 4) private BigDecimal billableDays = BigDecimal.ZERO;
        @Column(name = "ot_hours", precision = 10, scale = 4) private BigDecimal otHours = BigDecimal.ZERO;
        @Column(precision = 19, scale = 4) private BigDecimal rate = BigDecimal.ZERO;
        @Column(name = "gross_amount", precision = 19, scale = 4) private BigDecimal grossAmount = BigDecimal.ZERO;
        @Column(name = "ot_amount", precision = 19, scale = 4) private BigDecimal otAmount = BigDecimal.ZERO;
        @Column(name = "service_fee", precision = 19, scale = 4) private BigDecimal serviceFee = BigDecimal.ZERO;
        @Column(name = "taxable_amount", precision = 19, scale = 4) private BigDecimal taxableAmount = BigDecimal.ZERO;
        @Column(name = "tax_amount", precision = 19, scale = 4) private BigDecimal taxAmount = BigDecimal.ZERO;
        @Column(name = "line_total", precision = 19, scale = 4) private BigDecimal lineTotal = BigDecimal.ZERO;

        public UUID getId() { return id; } public void setId(UUID id) { this.id = id; }
        public UUID getTenantId() { return tenantId; } public void setTenantId(UUID v) { this.tenantId = v; }
        public UUID getInvoiceId() { return invoiceId; } public void setInvoiceId(UUID v) { this.invoiceId = v; }
        public int getSerialNo() { return serialNo; } public void setSerialNo(int v) { this.serialNo = v; }
        public String getDesignation() { return designation; } public void setDesignation(String v) { this.designation = v; }
        public String getItemCode() { return itemCode; } public void setItemCode(String v) { this.itemCode = v; }
        public String getDescription() { return description; } public void setDescription(String v) { this.description = v; }
        public String getHsnSac() { return hsnSac; } public void setHsnSac(String v) { this.hsnSac = v; }
        public BigDecimal getBillableDays() { return billableDays; } public void setBillableDays(BigDecimal v) { this.billableDays = v; }
        public BigDecimal getOtHours() { return otHours; } public void setOtHours(BigDecimal v) { this.otHours = v; }
        public BigDecimal getRate() { return rate; } public void setRate(BigDecimal v) { this.rate = v; }
        public BigDecimal getGrossAmount() { return grossAmount; } public void setGrossAmount(BigDecimal v) { this.grossAmount = v; }
        public BigDecimal getOtAmount() { return otAmount; } public void setOtAmount(BigDecimal v) { this.otAmount = v; }
        public BigDecimal getServiceFee() { return serviceFee; } public void setServiceFee(BigDecimal v) { this.serviceFee = v; }
        public BigDecimal getTaxableAmount() { return taxableAmount; } public void setTaxableAmount(BigDecimal v) { this.taxableAmount = v; }
        public BigDecimal getTaxAmount() { return taxAmount; } public void setTaxAmount(BigDecimal v) { this.taxAmount = v; }
        public BigDecimal getLineTotal() { return lineTotal; } public void setLineTotal(BigDecimal v) { this.lineTotal = v; }
    }

    @Entity @Table(name = "customer_receipts", uniqueConstraints = @UniqueConstraint(columnNames = {"tenant_id", "receipt_number"}))
    public static class CustomerReceipt {
        @Id private UUID id = UUID.randomUUID();
        @Column(name = "tenant_id", nullable = false) private UUID tenantId;
        @Column(name = "client_id") private UUID clientId;
        @Column(name = "receipt_number", nullable = false) private String receiptNumber;
        @Column(name = "receipt_date", nullable = false) private LocalDate receiptDate = LocalDate.now();
        @Column(name = "amount_received", precision = 19, scale = 4) private BigDecimal amountReceived = BigDecimal.ZERO;
        @Column(name = "tds_amount", precision = 19, scale = 4) private BigDecimal tdsAmount = BigDecimal.ZERO;
        @Column(name = "utr_number") private String utrNumber;
        @Column(name = "bank_name") private String bankName;
        private String status = "POSTED";
        @Column(name = "created_at", nullable = false) private Instant createdAt = Instant.now();

        public UUID getId() { return id; } public void setId(UUID id) { this.id = id; }
        public UUID getTenantId() { return tenantId; } public void setTenantId(UUID v) { this.tenantId = v; }
        public UUID getClientId() { return clientId; } public void setClientId(UUID v) { this.clientId = v; }
        public String getReceiptNumber() { return receiptNumber; } public void setReceiptNumber(String v) { this.receiptNumber = v; }
        public LocalDate getReceiptDate() { return receiptDate; } public void setReceiptDate(LocalDate v) { this.receiptDate = v; }
        public BigDecimal getAmountReceived() { return amountReceived; } public void setAmountReceived(BigDecimal v) { this.amountReceived = v; }
        public BigDecimal getTdsAmount() { return tdsAmount; } public void setTdsAmount(BigDecimal v) { this.tdsAmount = v; }
        public String getUtrNumber() { return utrNumber; } public void setUtrNumber(String v) { this.utrNumber = v; }
        public String getBankName() { return bankName; } public void setBankName(String v) { this.bankName = v; }
        public String getStatus() { return status; } public void setStatus(String v) { this.status = v; }
    }

    @Entity @Table(name = "ledger_accounts", uniqueConstraints = @UniqueConstraint(columnNames = {"tenant_id", "code"}))
    public static class LedgerAccount {
        @Id private UUID id = UUID.randomUUID();
        @Column(name = "tenant_id", nullable = false) private UUID tenantId;
        @Column(nullable = false) private String code;
        @Column(nullable = false) private String name;
        @Column(name = "account_type", nullable = false) private String accountType;
        private String status = "ACTIVE";
        public UUID getId() { return id; } public void setId(UUID id) { this.id = id; }
        public UUID getTenantId() { return tenantId; } public void setTenantId(UUID v) { this.tenantId = v; }
        public String getCode() { return code; } public void setCode(String v) { this.code = v; }
        public String getName() { return name; } public void setName(String v) { this.name = v; }
        public String getAccountType() { return accountType; } public void setAccountType(String v) { this.accountType = v; }
        public String getStatus() { return status; } public void setStatus(String v) { this.status = v; }
    }

    @Entity @Table(name = "journal_entries")
    public static class JournalEntry {
        @Id private UUID id = UUID.randomUUID();
        @Column(name = "tenant_id", nullable = false) private UUID tenantId;
        @Column(name = "entry_number", nullable = false) private String entryNumber;
        @Column(name = "entry_date", nullable = false) private LocalDate entryDate = LocalDate.now();
        @Column(name = "source_type") private String sourceType;
        private String narration;
        @Column(name = "total_debit", precision = 19, scale = 4) private BigDecimal totalDebit = BigDecimal.ZERO;
        @Column(name = "total_credit", precision = 19, scale = 4) private BigDecimal totalCredit = BigDecimal.ZERO;
        private String status = "POSTED";
        public UUID getId() { return id; } public void setId(UUID id) { this.id = id; }
        public UUID getTenantId() { return tenantId; } public void setTenantId(UUID v) { this.tenantId = v; }
        public String getEntryNumber() { return entryNumber; } public void setEntryNumber(String v) { this.entryNumber = v; }
        public LocalDate getEntryDate() { return entryDate; } public void setEntryDate(LocalDate v) { this.entryDate = v; }
        public String getSourceType() { return sourceType; } public void setSourceType(String v) { this.sourceType = v; }
        public String getNarration() { return narration; } public void setNarration(String v) { this.narration = v; }
        public BigDecimal getTotalDebit() { return totalDebit; } public void setTotalDebit(BigDecimal v) { this.totalDebit = v; }
        public BigDecimal getTotalCredit() { return totalCredit; } public void setTotalCredit(BigDecimal v) { this.totalCredit = v; }
        public String getStatus() { return status; } public void setStatus(String v) { this.status = v; }
    }
}
