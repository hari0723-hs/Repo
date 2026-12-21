package com.workpulse.customer;

import com.workpulse.common.ApiException;
import com.workpulse.common.AuditService;
import com.workpulse.common.TenantContext;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/customer")
public class CustomerController {

    public interface OrgRepo extends JpaRepository<CustomerEntities.Organization, UUID> {
        List<CustomerEntities.Organization> findByTenantIdOrderByNameAsc(UUID tenantId);
        Optional<CustomerEntities.Organization> findByIdAndTenantId(UUID id, UUID tenantId);
    }
    public interface ClientRepo extends JpaRepository<CustomerEntities.Client, UUID> {
        List<CustomerEntities.Client> findByTenantIdOrderByNameAsc(UUID tenantId);
        Optional<CustomerEntities.Client> findByIdAndTenantId(UUID id, UUID tenantId);
        long countByTenantIdAndStatus(UUID tenantId, String status);
    }
    public interface VisitRepo extends JpaRepository<CustomerEntities.ClientVisit, UUID> {
        List<CustomerEntities.ClientVisit> findByTenantIdOrderByVisitDateDesc(UUID tenantId);
    }

    private final OrgRepo orgRepo;
    private final ClientRepo clientRepo;
    private final VisitRepo visitRepo;
    private final AuditService auditService;

    public CustomerController(OrgRepo orgRepo, ClientRepo clientRepo, VisitRepo visitRepo, AuditService auditService) {
        this.orgRepo = orgRepo;
        this.clientRepo = clientRepo;
        this.visitRepo = visitRepo;
        this.auditService = auditService;
    }

    @GetMapping("/organizations")
    public List<CustomerEntities.Organization> listOrgs() {
        return orgRepo.findByTenantIdOrderByNameAsc(TenantContext.requireTenantId());
    }

    @PostMapping("/organizations")
    @Transactional
    public CustomerEntities.Organization createOrg(@RequestBody CustomerEntities.Organization o) {
        UUID tenantId = TenantContext.requireTenantId();
        o.setId(UUID.randomUUID());
        o.setTenantId(tenantId);
        o.setCode(o.getCode().trim().toUpperCase());
        o = orgRepo.save(o);
        auditService.record(tenantId, "CUSTOMER", "CREATE_ORG", "ORGANIZATION", o.getId().toString(), "Organization created", "{}");
        return o;
    }

    @GetMapping("/clients")
    public List<CustomerEntities.Client> listClients() {
        return clientRepo.findByTenantIdOrderByNameAsc(TenantContext.requireTenantId());
    }

    @GetMapping("/clients/{id}")
    public CustomerEntities.Client getClient(@PathVariable UUID id) {
        return clientRepo.findByIdAndTenantId(id, TenantContext.requireTenantId())
                .orElseThrow(() -> ApiException.notFound("Client not found"));
    }

    @PostMapping("/clients")
    @Transactional
    public CustomerEntities.Client createClient(@RequestBody CustomerEntities.Client c) {
        UUID tenantId = TenantContext.requireTenantId();
        c.setId(UUID.randomUUID());
        c.setTenantId(tenantId);
        c.setCode(c.getCode().trim().toUpperCase());
        c = clientRepo.save(c);
        auditService.record(tenantId, "CUSTOMER", "CREATE_CLIENT", "CLIENT", c.getId().toString(), "Client created", "{}");
        return c;
    }

    @GetMapping("/visits")
    public List<CustomerEntities.ClientVisit> listVisits() {
        return visitRepo.findByTenantIdOrderByVisitDateDesc(TenantContext.requireTenantId());
    }

    @PostMapping("/visits")
    @Transactional
    public CustomerEntities.ClientVisit createVisit(@RequestBody CustomerEntities.ClientVisit v) {
        v.setId(UUID.randomUUID());
        v.setTenantId(TenantContext.requireTenantId());
        return visitRepo.save(v);
    }
}
