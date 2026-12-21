package com.workpulse.contract;

import com.workpulse.common.ApiException;
import com.workpulse.common.AuditService;
import com.workpulse.common.AuthenticatedUser;
import com.workpulse.common.TenantContext;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.*;

@RestController
@RequestMapping("/api/v1/contracts")
public class ContractController {

    public interface ContractRepo extends JpaRepository<ContractEntities.ClientContract, UUID> {
        List<ContractEntities.ClientContract> findByTenantIdOrderByStartDateDesc(UUID tenantId);
        Optional<ContractEntities.ClientContract> findByIdAndTenantId(UUID id, UUID tenantId);
    }
    public interface ResourceRepo extends JpaRepository<ContractEntities.ContractResource, UUID> {
        List<ContractEntities.ContractResource> findByTenantIdAndContractId(UUID tenantId, UUID contractId);
        Optional<ContractEntities.ContractResource> findByIdAndTenantId(UUID id, UUID tenantId);
    }
    public interface RevisionRepo extends JpaRepository<ContractEntities.ContractRevision, UUID> {
        List<ContractEntities.ContractRevision> findByTenantIdAndContractIdOrderByVersionNoDesc(UUID tenantId, UUID contractId);
    }

    private final ContractRepo contractRepo;
    private final ResourceRepo resourceRepo;
    private final RevisionRepo revisionRepo;
    private final AuditService auditService;

    public ContractController(ContractRepo contractRepo, ResourceRepo resourceRepo, RevisionRepo revisionRepo, AuditService auditService) {
        this.contractRepo = contractRepo;
        this.resourceRepo = resourceRepo;
        this.revisionRepo = revisionRepo;
        this.auditService = auditService;
    }

    @GetMapping
    public List<ContractEntities.ClientContract> list() {
        return contractRepo.findByTenantIdOrderByStartDateDesc(TenantContext.requireTenantId());
    }

    @GetMapping("/{id}")
    public Map<String, Object> get(@PathVariable UUID id) {
        UUID tenantId = TenantContext.requireTenantId();
        var c = contractRepo.findByIdAndTenantId(id, tenantId).orElseThrow(() -> ApiException.notFound("Contract not found"));
        return Map.of(
                "contract", c,
                "resources", resourceRepo.findByTenantIdAndContractId(tenantId, id),
                "revisions", revisionRepo.findByTenantIdAndContractIdOrderByVersionNoDesc(tenantId, id)
        );
    }

    @PostMapping
    @Transactional
    public ContractEntities.ClientContract create(@RequestBody ContractEntities.ClientContract c) {
        UUID tenantId = TenantContext.requireTenantId();
        c.setId(UUID.randomUUID());
        c.setTenantId(tenantId);
        c.setContractNumber(c.getContractNumber().trim().toUpperCase());
        if (c.getDivisorDays() == null || c.getDivisorDays().compareTo(BigDecimal.ZERO) <= 0) {
            throw ApiException.badRequest("ZERO_DIVISOR", "Divisor days must be greater than zero");
        }
        c = contractRepo.save(c);
        auditService.record(tenantId, "CONTRACTS", "CREATE", "CLIENT_CONTRACT", c.getId().toString(), "Contract created", "{}");
        return c;
    }

    @PostMapping("/{contractId}/resources")
    @Transactional
    public ContractEntities.ContractResource addResource(@PathVariable UUID contractId, @RequestBody ContractEntities.ContractResource r) {
        UUID tenantId = TenantContext.requireTenantId();
        contractRepo.findByIdAndTenantId(contractId, tenantId).orElseThrow(() -> ApiException.notFound("Contract not found"));
        r.setId(UUID.randomUUID());
        r.setTenantId(tenantId);
        r.setContractId(contractId);
        if (r.getEffectiveFrom() == null) r.setEffectiveFrom(LocalDate.now());
        return resourceRepo.save(r);
    }

    public record ReviseReq(UUID resourceId, LocalDate effectiveFrom, BigDecimal newMonthlyGross, BigDecimal newBillingRate, String reason) {}

    @PostMapping("/{contractId}/revise")
    @Transactional
    public ContractEntities.ContractRevision revise(@PathVariable UUID contractId, @RequestBody ReviseReq req) {
        AuthenticatedUser user = TenantContext.requireUser();
        var contract = contractRepo.findByIdAndTenantId(contractId, user.tenantId())
                .orElseThrow(() -> ApiException.notFound("Contract not found"));

        BigDecimal prevGross = BigDecimal.ZERO;
        BigDecimal prevBill = BigDecimal.ZERO;
        if (req.resourceId() != null) {
            var res = resourceRepo.findByIdAndTenantId(req.resourceId(), user.tenantId())
                    .orElseThrow(() -> ApiException.notFound("Contract resource not found"));
            prevGross = res.getMonthlyGross();
            prevBill = res.getMonthlyBillingRate();
            res.setMonthlyGross(req.newMonthlyGross());
            res.setMonthlyBillingRate(req.newBillingRate());
            res.setEffectiveFrom(req.effectiveFrom() != null ? req.effectiveFrom() : LocalDate.now());
            resourceRepo.save(res);
        }

        int nextVer = contract.getCurrentVersionNo() + 1;
        contract.setCurrentVersionNo(nextVer);
        contractRepo.save(contract);

        var rev = new ContractEntities.ContractRevision();
        rev.setTenantId(user.tenantId());
        rev.setContractId(contractId);
        rev.setVersionNo(nextVer);
        rev.setEffectiveFrom(req.effectiveFrom() != null ? req.effectiveFrom() : LocalDate.now());
        rev.setPreviousMonthlyGross(prevGross);
        rev.setNewMonthlyGross(req.newMonthlyGross());
        rev.setPreviousBillingRate(prevBill);
        rev.setNewBillingRate(req.newBillingRate());
        rev.setReason(req.reason());
        rev.setCreatedByName(user.fullName());
        rev.setApprovedByName(user.fullName());
        rev = revisionRepo.save(rev);

        auditService.record(user.tenantId(), "CONTRACTS", "REVISE", "CLIENT_CONTRACT", contractId.toString(),
                req.reason(), "{\"versionNo\":" + nextVer + "}");
        return rev;
    }
}
