package com.workpulse.customer;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;
import java.util.UUID;

public final class CustomerEntities {
    private CustomerEntities() {}

    @Entity @Table(name = "organizations", uniqueConstraints = @UniqueConstraint(columnNames = {"tenant_id", "code"}))
    public static class Organization {
        @Id private UUID id = UUID.randomUUID();
        @Column(name = "tenant_id", nullable = false) private UUID tenantId;
        @Column(nullable = false) private String code;
        @Column(nullable = false) private String name;
        @Column(name = "legal_name") private String legalName;
        @Column(name = "short_name") private String shortName;
        private String industry;
        @Column(name = "branch_id") private UUID branchId;
        private String pan;
        private String tan;
        private String gstin;
        @Column(name = "contact_name") private String contactName;
        private String mobile;
        private String email;
        private String address;
        @Column(name = "credit_days") private Integer creditDays = 30;
        @Column(name = "credit_limit", precision = 19, scale = 4) private BigDecimal creditLimit = BigDecimal.ZERO;
        @Column(name = "invoice_cycle") private String invoiceCycle = "MONTHLY";
        @Column(name = "po_required", nullable = false) private boolean poRequired = false;
        @Column(nullable = false) private String status = "ACTIVE";
        @Column(name = "created_at", nullable = false) private Instant createdAt = Instant.now();
        @Version private Long version = 0L;
        public UUID getId() { return id; } public void setId(UUID id) { this.id = id; }
        public UUID getTenantId() { return tenantId; } public void setTenantId(UUID tenantId) { this.tenantId = tenantId; }
        public String getCode() { return code; } public void setCode(String code) { this.code = code; }
        public String getName() { return name; } public void setName(String name) { this.name = name; }
        public String getLegalName() { return legalName; } public void setLegalName(String legalName) { this.legalName = legalName; }
        public String getShortName() { return shortName; } public void setShortName(String shortName) { this.shortName = shortName; }
        public String getIndustry() { return industry; } public void setIndustry(String industry) { this.industry = industry; }
        public UUID getBranchId() { return branchId; } public void setBranchId(UUID branchId) { this.branchId = branchId; }
        public String getPan() { return pan; } public void setPan(String pan) { this.pan = pan; }
        public String getTan() { return tan; } public void setTan(String tan) { this.tan = tan; }
        public String getGstin() { return gstin; } public void setGstin(String gstin) { this.gstin = gstin; }
        public String getContactName() { return contactName; } public void setContactName(String contactName) { this.contactName = contactName; }
        public String getMobile() { return mobile; } public void setMobile(String mobile) { this.mobile = mobile; }
        public String getEmail() { return email; } public void setEmail(String email) { this.email = email; }
        public String getAddress() { return address; } public void setAddress(String address) { this.address = address; }
        public Integer getCreditDays() { return creditDays; } public void setCreditDays(Integer creditDays) { this.creditDays = creditDays; }
        public BigDecimal getCreditLimit() { return creditLimit; } public void setCreditLimit(BigDecimal creditLimit) { this.creditLimit = creditLimit; }
        public String getInvoiceCycle() { return invoiceCycle; } public void setInvoiceCycle(String invoiceCycle) { this.invoiceCycle = invoiceCycle; }
        public boolean isPoRequired() { return poRequired; } public void setPoRequired(boolean poRequired) { this.poRequired = poRequired; }
        public String getStatus() { return status; } public void setStatus(String status) { this.status = status; }
    }

    @Entity @Table(name = "clients", uniqueConstraints = @UniqueConstraint(columnNames = {"tenant_id", "code"}))
    public static class Client {
        @Id private UUID id = UUID.randomUUID();
        @Column(name = "tenant_id", nullable = false) private UUID tenantId;
        @Column(name = "organization_id") private UUID organizationId;
        @Column(name = "branch_id") private UUID branchId;
        @Column(nullable = false) private String code;
        @Column(nullable = false) private String name;
        @Column(name = "short_name") private String shortName;
        @Column(name = "client_group") private String clientGroup;
        @Column(name = "site_name") private String siteName;
        @Column(name = "site_address") private String siteAddress;
        private String state;
        @Column(name = "state_code") private String stateCode;
        private String gstin;
        @Column(name = "place_of_supply") private String placeOfSupply;
        @Column(name = "contact_name") private String contactName;
        @Column(name = "contact_phone") private String contactPhone;
        @Column(name = "contact_email") private String contactEmail;
        @Column(name = "reporting_officer") private String reportingOfficer;
        @Column(precision = 12, scale = 7) private BigDecimal latitude;
        @Column(precision = 12, scale = 7) private BigDecimal longitude;
        @Column(name = "geofence_radius_m") private Integer geofenceRadiusM = 200;
        @Column(name = "default_shift") private String defaultShift = "GENERAL";
        @Column(name = "weekly_off") private String weeklyOff = "SUNDAY";
        @Column(name = "invoice_day") private Integer invoiceDay = 5;
        @Column(name = "service_charge_percent", precision = 10, scale = 4) private BigDecimal serviceChargePercent = BigDecimal.ZERO;
        @Column(name = "portal_enabled", nullable = false) private boolean portalEnabled = false;
        @Column(nullable = false) private String status = "ACTIVE";
        @Column(name = "created_at", nullable = false) private Instant createdAt = Instant.now();
        @Version private Long version = 0L;
        public UUID getId() { return id; } public void setId(UUID id) { this.id = id; }
        public UUID getTenantId() { return tenantId; } public void setTenantId(UUID tenantId) { this.tenantId = tenantId; }
        public UUID getOrganizationId() { return organizationId; } public void setOrganizationId(UUID organizationId) { this.organizationId = organizationId; }
        public UUID getBranchId() { return branchId; } public void setBranchId(UUID branchId) { this.branchId = branchId; }
        public String getCode() { return code; } public void setCode(String code) { this.code = code; }
        public String getName() { return name; } public void setName(String name) { this.name = name; }
        public String getShortName() { return shortName; } public void setShortName(String shortName) { this.shortName = shortName; }
        public String getClientGroup() { return clientGroup; } public void setClientGroup(String clientGroup) { this.clientGroup = clientGroup; }
        public String getSiteName() { return siteName; } public void setSiteName(String siteName) { this.siteName = siteName; }
        public String getSiteAddress() { return siteAddress; } public void setSiteAddress(String siteAddress) { this.siteAddress = siteAddress; }
        public String getState() { return state; } public void setState(String state) { this.state = state; }
        public String getStateCode() { return stateCode; } public void setStateCode(String stateCode) { this.stateCode = stateCode; }
        public String getGstin() { return gstin; } public void setGstin(String gstin) { this.gstin = gstin; }
        public String getPlaceOfSupply() { return placeOfSupply; } public void setPlaceOfSupply(String placeOfSupply) { this.placeOfSupply = placeOfSupply; }
        public String getContactName() { return contactName; } public void setContactName(String contactName) { this.contactName = contactName; }
        public String getContactPhone() { return contactPhone; } public void setContactPhone(String contactPhone) { this.contactPhone = contactPhone; }
        public String getContactEmail() { return contactEmail; } public void setContactEmail(String contactEmail) { this.contactEmail = contactEmail; }
        public String getReportingOfficer() { return reportingOfficer; } public void setReportingOfficer(String reportingOfficer) { this.reportingOfficer = reportingOfficer; }
        public BigDecimal getLatitude() { return latitude; } public void setLatitude(BigDecimal latitude) { this.latitude = latitude; }
        public BigDecimal getLongitude() { return longitude; } public void setLongitude(BigDecimal longitude) { this.longitude = longitude; }
        public Integer getGeofenceRadiusM() { return geofenceRadiusM; } public void setGeofenceRadiusM(Integer geofenceRadiusM) { this.geofenceRadiusM = geofenceRadiusM; }
        public String getDefaultShift() { return defaultShift; } public void setDefaultShift(String defaultShift) { this.defaultShift = defaultShift; }
        public String getWeeklyOff() { return weeklyOff; } public void setWeeklyOff(String weeklyOff) { this.weeklyOff = weeklyOff; }
        public Integer getInvoiceDay() { return invoiceDay; } public void setInvoiceDay(Integer invoiceDay) { this.invoiceDay = invoiceDay; }
        public BigDecimal getServiceChargePercent() { return serviceChargePercent; } public void setServiceChargePercent(BigDecimal serviceChargePercent) { this.serviceChargePercent = serviceChargePercent; }
        public boolean isPortalEnabled() { return portalEnabled; } public void setPortalEnabled(boolean portalEnabled) { this.portalEnabled = portalEnabled; }
        public String getStatus() { return status; } public void setStatus(String status) { this.status = status; }
    }

    @Entity @Table(name = "client_visits")
    public static class ClientVisit {
        @Id private UUID id = UUID.randomUUID();
        @Column(name = "tenant_id", nullable = false) private UUID tenantId;
        @Column(name = "client_id") private UUID clientId;
        @Column(name = "officer_name", nullable = false) private String officerName;
        @Column(name = "visit_date", nullable = false) private LocalDate visitDate;
        private String purpose;
        @Column(columnDefinition = "TEXT") private String observations;
        @Column(columnDefinition = "TEXT") private String issues;
        @Column(columnDefinition = "TEXT") private String feedback;
        @Column(name = "corrective_action", columnDefinition = "TEXT") private String correctiveAction;
        @Column(name = "next_visit_date") private LocalDate nextVisitDate;
        @Column(name = "approval_status") private String approvalStatus = "PENDING";
        @Column(name = "created_at", nullable = false) private Instant createdAt = Instant.now();
        public UUID getId() { return id; } public void setId(UUID id) { this.id = id; }
        public UUID getTenantId() { return tenantId; } public void setTenantId(UUID tenantId) { this.tenantId = tenantId; }
        public UUID getClientId() { return clientId; } public void setClientId(UUID clientId) { this.clientId = clientId; }
        public String getOfficerName() { return officerName; } public void setOfficerName(String officerName) { this.officerName = officerName; }
        public LocalDate getVisitDate() { return visitDate; } public void setVisitDate(LocalDate visitDate) { this.visitDate = visitDate; }
        public String getPurpose() { return purpose; } public void setPurpose(String purpose) { this.purpose = purpose; }
        public String getObservations() { return observations; } public void setObservations(String observations) { this.observations = observations; }
        public String getIssues() { return issues; } public void setIssues(String issues) { this.issues = issues; }
        public String getFeedback() { return feedback; } public void setFeedback(String feedback) { this.feedback = feedback; }
        public String getCorrectiveAction() { return correctiveAction; } public void setCorrectiveAction(String correctiveAction) { this.correctiveAction = correctiveAction; }
        public LocalDate getNextVisitDate() { return nextVisitDate; } public void setNextVisitDate(LocalDate nextVisitDate) { this.nextVisitDate = nextVisitDate; }
        public String getApprovalStatus() { return approvalStatus; } public void setApprovalStatus(String approvalStatus) { this.approvalStatus = approvalStatus; }
    }
}
