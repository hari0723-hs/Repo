package com.workpulse.agency;

import jakarta.persistence.*;
import java.time.Instant;
import java.time.LocalDate;
import java.util.UUID;

public final class AgencyEntities {
    private AgencyEntities() {}

    @Entity @Table(name = "zones", uniqueConstraints = @UniqueConstraint(columnNames = {"tenant_id", "code"}))
    public static class Zone {
        @Id private UUID id = UUID.randomUUID();
        @Column(name = "tenant_id", nullable = false) private UUID tenantId;
        @Column(name = "company_id") private UUID companyId;
        @Column(nullable = false) private String code;
        @Column(nullable = false) private String name;
        @Column(name = "manager_name") private String managerName;
        @Column(name = "states_covered") private String statesCovered;
        @Column(nullable = false) private String status = "ACTIVE";
        @Column(name = "created_at", nullable = false) private Instant createdAt = Instant.now();
        @Column(name = "updated_at", nullable = false) private Instant updatedAt = Instant.now();
        @Version private Long version = 0L;
        public UUID getId() { return id; } public void setId(UUID id) { this.id = id; }
        public UUID getTenantId() { return tenantId; } public void setTenantId(UUID tenantId) { this.tenantId = tenantId; }
        public UUID getCompanyId() { return companyId; } public void setCompanyId(UUID companyId) { this.companyId = companyId; }
        public String getCode() { return code; } public void setCode(String code) { this.code = code; }
        public String getName() { return name; } public void setName(String name) { this.name = name; }
        public String getManagerName() { return managerName; } public void setManagerName(String managerName) { this.managerName = managerName; }
        public String getStatesCovered() { return statesCovered; } public void setStatesCovered(String statesCovered) { this.statesCovered = statesCovered; }
        public String getStatus() { return status; } public void setStatus(String status) { this.status = status; }
        public Instant getCreatedAt() { return createdAt; }
        public Long getVersion() { return version; }
    }

    @Entity @Table(name = "branches", uniqueConstraints = @UniqueConstraint(columnNames = {"tenant_id", "code"}))
    public static class Branch {
        @Id private UUID id = UUID.randomUUID();
        @Column(name = "tenant_id", nullable = false) private UUID tenantId;
        @Column(name = "company_id") private UUID companyId;
        @Column(name = "zone_id") private UUID zoneId;
        @Column(nullable = false) private String code;
        @Column(nullable = false) private String name;
        private String vertical;
        @Column(name = "manager_name") private String managerName;
        private String email;
        private String phone;
        private String address;
        private String city;
        private String state;
        @Column(name = "pin_code") private String pinCode;
        private String gstin;
        @Column(name = "pf_code") private String pfCode;
        @Column(name = "esic_code") private String esicCode;
        @Column(nullable = false) private String status = "ACTIVE";
        @Column(name = "created_at", nullable = false) private Instant createdAt = Instant.now();
        @Column(name = "updated_at", nullable = false) private Instant updatedAt = Instant.now();
        @Version private Long version = 0L;
        public UUID getId() { return id; } public void setId(UUID id) { this.id = id; }
        public UUID getTenantId() { return tenantId; } public void setTenantId(UUID tenantId) { this.tenantId = tenantId; }
        public UUID getCompanyId() { return companyId; } public void setCompanyId(UUID companyId) { this.companyId = companyId; }
        public UUID getZoneId() { return zoneId; } public void setZoneId(UUID zoneId) { this.zoneId = zoneId; }
        public String getCode() { return code; } public void setCode(String code) { this.code = code; }
        public String getName() { return name; } public void setName(String name) { this.name = name; }
        public String getVertical() { return vertical; } public void setVertical(String vertical) { this.vertical = vertical; }
        public String getManagerName() { return managerName; } public void setManagerName(String managerName) { this.managerName = managerName; }
        public String getEmail() { return email; } public void setEmail(String email) { this.email = email; }
        public String getPhone() { return phone; } public void setPhone(String phone) { this.phone = phone; }
        public String getAddress() { return address; } public void setAddress(String address) { this.address = address; }
        public String getCity() { return city; } public void setCity(String city) { this.city = city; }
        public String getState() { return state; } public void setState(String state) { this.state = state; }
        public String getPinCode() { return pinCode; } public void setPinCode(String pinCode) { this.pinCode = pinCode; }
        public String getGstin() { return gstin; } public void setGstin(String gstin) { this.gstin = gstin; }
        public String getPfCode() { return pfCode; } public void setPfCode(String pfCode) { this.pfCode = pfCode; }
        public String getEsicCode() { return esicCode; } public void setEsicCode(String esicCode) { this.esicCode = esicCode; }
        public String getStatus() { return status; } public void setStatus(String status) { this.status = status; }
        public Instant getCreatedAt() { return createdAt; }
        public Long getVersion() { return version; }
    }

    @Entity @Table(name = "agency_bank_accounts")
    public static class AgencyBankAccount {
        @Id private UUID id = UUID.randomUUID();
        @Column(name = "tenant_id", nullable = false) private UUID tenantId;
        @Column(name = "company_id") private UUID companyId;
        @Column(name = "account_holder", nullable = false) private String accountHolder;
        @Column(name = "bank_name", nullable = false) private String bankName;
        @Column(name = "branch_name") private String branchName;
        @Column(name = "account_number_masked", nullable = false) private String accountNumberMasked;
        @Column(name = "account_number_enc", nullable = false) private String accountNumberEnc;
        @Column(nullable = false) private String ifsc;
        @Column(name = "account_type") private String accountType = "CURRENT";
        @Column(name = "transfer_format") private String transferFormat = "GENERIC_CSV";
        @Column(name = "default_billing", nullable = false) private boolean defaultBilling = false;
        @Column(name = "default_salary", nullable = false) private boolean defaultSalary = false;
        @Column(nullable = false) private String status = "ACTIVE";
        @Column(name = "created_at", nullable = false) private Instant createdAt = Instant.now();
        @Version private Long version = 0L;
        public UUID getId() { return id; } public void setId(UUID id) { this.id = id; }
        public UUID getTenantId() { return tenantId; } public void setTenantId(UUID tenantId) { this.tenantId = tenantId; }
        public UUID getCompanyId() { return companyId; } public void setCompanyId(UUID companyId) { this.companyId = companyId; }
        public String getAccountHolder() { return accountHolder; } public void setAccountHolder(String accountHolder) { this.accountHolder = accountHolder; }
        public String getBankName() { return bankName; } public void setBankName(String bankName) { this.bankName = bankName; }
        public String getBranchName() { return branchName; } public void setBranchName(String branchName) { this.branchName = branchName; }
        public String getAccountNumberMasked() { return accountNumberMasked; } public void setAccountNumberMasked(String accountNumberMasked) { this.accountNumberMasked = accountNumberMasked; }
        public String getAccountNumberEnc() { return accountNumberEnc; } public void setAccountNumberEnc(String accountNumberEnc) { this.accountNumberEnc = accountNumberEnc; }
        public String getIfsc() { return ifsc; } public void setIfsc(String ifsc) { this.ifsc = ifsc; }
        public String getAccountType() { return accountType; } public void setAccountType(String accountType) { this.accountType = accountType; }
        public String getTransferFormat() { return transferFormat; } public void setTransferFormat(String transferFormat) { this.transferFormat = transferFormat; }
        public boolean isDefaultBilling() { return defaultBilling; } public void setDefaultBilling(boolean defaultBilling) { this.defaultBilling = defaultBilling; }
        public boolean isDefaultSalary() { return defaultSalary; } public void setDefaultSalary(boolean defaultSalary) { this.defaultSalary = defaultSalary; }
        public String getStatus() { return status; } public void setStatus(String status) { this.status = status; }
    }

    @Entity @Table(name = "master_attributes", uniqueConstraints = @UniqueConstraint(columnNames = {"tenant_id", "category", "code"}))
    public static class MasterAttribute {
        @Id private UUID id = UUID.randomUUID();
        @Column(name = "tenant_id", nullable = false) private UUID tenantId;
        @Column(nullable = false) private String category;
        @Column(nullable = false) private String code;
        @Column(nullable = false) private String name;
        @Column(name = "short_name") private String shortName;
        private String scope = "ALL";
        private String description;
        @Column(name = "sort_order") private int sortOrder = 0;
        @Column(name = "config_json", columnDefinition = "TEXT") private String configJson = "{}";
        @Column(name = "valid_from") private LocalDate validFrom;
        @Column(name = "valid_to") private LocalDate validTo;
        @Column(nullable = false) private String status = "ACTIVE";
        @Column(name = "created_at", nullable = false) private Instant createdAt = Instant.now();
        @Version private Long version = 0L;
        public UUID getId() { return id; } public void setId(UUID id) { this.id = id; }
        public UUID getTenantId() { return tenantId; } public void setTenantId(UUID tenantId) { this.tenantId = tenantId; }
        public String getCategory() { return category; } public void setCategory(String category) { this.category = category; }
        public String getCode() { return code; } public void setCode(String code) { this.code = code; }
        public String getName() { return name; } public void setName(String name) { this.name = name; }
        public String getShortName() { return shortName; } public void setShortName(String shortName) { this.shortName = shortName; }
        public String getScope() { return scope; } public void setScope(String scope) { this.scope = scope; }
        public String getDescription() { return description; } public void setDescription(String description) { this.description = description; }
        public int getSortOrder() { return sortOrder; } public void setSortOrder(int sortOrder) { this.sortOrder = sortOrder; }
        public String getConfigJson() { return configJson; } public void setConfigJson(String configJson) { this.configJson = configJson; }
        public LocalDate getValidFrom() { return validFrom; } public void setValidFrom(LocalDate validFrom) { this.validFrom = validFrom; }
        public LocalDate getValidTo() { return validTo; } public void setValidTo(LocalDate validTo) { this.validTo = validTo; }
        public String getStatus() { return status; } public void setStatus(String status) { this.status = status; }
    }

    @Entity @Table(name = "number_series", uniqueConstraints = @UniqueConstraint(columnNames = {"tenant_id", "module", "branch_code", "financial_year"}))
    public static class NumberSeries {
        @Id private UUID id = UUID.randomUUID();
        @Column(name = "tenant_id", nullable = false) private UUID tenantId;
        @Column(nullable = false) private String module;
        @Column(name = "branch_code") private String branchCode = "ALL";
        @Column(name = "financial_year", nullable = false) private String financialYear;
        private String prefix = "";
        private String suffix = "";
        private int padding = 5;
        @Column(name = "start_value") private long startValue = 1;
        @Column(name = "current_value") private long currentValue = 0;
        @Column(name = "reset_policy") private String resetPolicy = "YEARLY";
        @Column(nullable = false) private String status = "ACTIVE";
        @Version private Long version = 0L;
        public UUID getId() { return id; } public void setId(UUID id) { this.id = id; }
        public UUID getTenantId() { return tenantId; } public void setTenantId(UUID tenantId) { this.tenantId = tenantId; }
        public String getModule() { return module; } public void setModule(String module) { this.module = module; }
        public String getBranchCode() { return branchCode; } public void setBranchCode(String branchCode) { this.branchCode = branchCode; }
        public String getFinancialYear() { return financialYear; } public void setFinancialYear(String financialYear) { this.financialYear = financialYear; }
        public String getPrefix() { return prefix; } public void setPrefix(String prefix) { this.prefix = prefix; }
        public String getSuffix() { return suffix; } public void setSuffix(String suffix) { this.suffix = suffix; }
        public int getPadding() { return padding; } public void setPadding(int padding) { this.padding = padding; }
        public long getStartValue() { return startValue; } public void setStartValue(long startValue) { this.startValue = startValue; }
        public long getCurrentValue() { return currentValue; } public void setCurrentValue(long currentValue) { this.currentValue = currentValue; }
        public String getResetPolicy() { return resetPolicy; } public void setResetPolicy(String resetPolicy) { this.resetPolicy = resetPolicy; }
        public String getStatus() { return status; } public void setStatus(String status) { this.status = status; }
    }
}
