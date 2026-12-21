package com.workpulse.auth;

import jakarta.persistence.*;
import java.time.Instant;
import java.time.LocalDate;
import java.util.UUID;

@Entity
@Table(name = "companies", uniqueConstraints = @UniqueConstraint(columnNames = {"tenant_id", "code"}))
public class Company {
    @Id private UUID id = UUID.randomUUID();
    @Column(name = "tenant_id", nullable = false) private UUID tenantId;
    @Column(nullable = false) private String code;
    @Column(name = "legal_name", nullable = false) private String legalName;
    @Column(name = "trade_name") private String tradeName;
    @Column(name = "short_name") private String shortName;
    @Column(name = "company_type") private String companyType;
    private String category;
    private String industry;
    @Column(name = "incorporation_date") private LocalDate incorporationDate;
    @Column(name = "registration_no") private String registrationNo;
    private String website;
    private String email;
    private String phone;
    @Column(name = "address_line1") private String addressLine1;
    private String city;
    private String state;
    private String country = "India";
    @Column(name = "pin_code") private String pinCode;
    private String pan;
    private String tan;
    private String gstin;
    private String cin;
    @Column(name = "pf_code") private String pfCode;
    @Column(name = "esic_code") private String esicCode;
    @Column(name = "fy_start_month") private Integer fyStartMonth = 4;
    private String currency = "INR";
    private String timezone = "Asia/Kolkata";
    @Column(name = "logo_url") private String logoUrl;
    @Column(name = "watermark_text") private String watermarkText;
    @Column(nullable = false) private String status = "ACTIVE";
    @Column(name = "created_at", nullable = false) private Instant createdAt = Instant.now();
    @Column(name = "updated_at", nullable = false) private Instant updatedAt = Instant.now();
    @Version private Long version = 0L;

    public UUID getId() { return id; }
    public void setId(UUID id) { this.id = id; }
    public UUID getTenantId() { return tenantId; }
    public void setTenantId(UUID tenantId) { this.tenantId = tenantId; }
    public String getCode() { return code; }
    public void setCode(String code) { this.code = code; }
    public String getLegalName() { return legalName; }
    public void setLegalName(String legalName) { this.legalName = legalName; }
    public String getTradeName() { return tradeName; }
    public void setTradeName(String tradeName) { this.tradeName = tradeName; }
    public String getShortName() { return shortName; }
    public void setShortName(String shortName) { this.shortName = shortName; }
    public String getCompanyType() { return companyType; }
    public void setCompanyType(String companyType) { this.companyType = companyType; }
    public String getCategory() { return category; }
    public void setCategory(String category) { this.category = category; }
    public String getIndustry() { return industry; }
    public void setIndustry(String industry) { this.industry = industry; }
    public LocalDate getIncorporationDate() { return incorporationDate; }
    public void setIncorporationDate(LocalDate incorporationDate) { this.incorporationDate = incorporationDate; }
    public String getRegistrationNo() { return registrationNo; }
    public void setRegistrationNo(String registrationNo) { this.registrationNo = registrationNo; }
    public String getWebsite() { return website; }
    public void setWebsite(String website) { this.website = website; }
    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }
    public String getPhone() { return phone; }
    public void setPhone(String phone) { this.phone = phone; }
    public String getAddressLine1() { return addressLine1; }
    public void setAddressLine1(String addressLine1) { this.addressLine1 = addressLine1; }
    public String getCity() { return city; }
    public void setCity(String city) { this.city = city; }
    public String getState() { return state; }
    public void setState(String state) { this.state = state; }
    public String getCountry() { return country; }
    public void setCountry(String country) { this.country = country; }
    public String getPinCode() { return pinCode; }
    public void setPinCode(String pinCode) { this.pinCode = pinCode; }
    public String getPan() { return pan; }
    public void setPan(String pan) { this.pan = pan; }
    public String getTan() { return tan; }
    public void setTan(String tan) { this.tan = tan; }
    public String getGstin() { return gstin; }
    public void setGstin(String gstin) { this.gstin = gstin; }
    public String getCin() { return cin; }
    public void setCin(String cin) { this.cin = cin; }
    public String getPfCode() { return pfCode; }
    public void setPfCode(String pfCode) { this.pfCode = pfCode; }
    public String getEsicCode() { return esicCode; }
    public void setEsicCode(String esicCode) { this.esicCode = esicCode; }
    public Integer getFyStartMonth() { return fyStartMonth; }
    public void setFyStartMonth(Integer fyStartMonth) { this.fyStartMonth = fyStartMonth; }
    public String getCurrency() { return currency; }
    public void setCurrency(String currency) { this.currency = currency; }
    public String getTimezone() { return timezone; }
    public void setTimezone(String timezone) { this.timezone = timezone; }
    public String getLogoUrl() { return logoUrl; }
    public void setLogoUrl(String logoUrl) { this.logoUrl = logoUrl; }
    public String getWatermarkText() { return watermarkText; }
    public void setWatermarkText(String watermarkText) { this.watermarkText = watermarkText; }
    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
    public Instant getCreatedAt() { return createdAt; }
    public Instant getUpdatedAt() { return updatedAt; }
    public void setUpdatedAt(Instant updatedAt) { this.updatedAt = updatedAt; }
    public Long getVersion() { return version; }
}
