package com.workpulse;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.pdmodel.PDPage;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;

import java.io.ByteArrayOutputStream;
import java.math.BigDecimal;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class WorkPulseIntegrationTest {

    @Autowired private MockMvc mvc;
    @Autowired private ObjectMapper om;

    private String registerTenant(String code, String email) throws Exception {
        String body = om.writeValueAsString(Map.of(
                "companyCode", code,
                "companyName", "Test Corp " + code,
                "adminName", "Admin " + code,
                "adminEmail", email,
                "password", "StrongPass!2026"
        ));
        String res = mvc.perform(post("/api/v1/auth/register-tenant")
                        .contentType(MediaType.APPLICATION_JSON).content(body))
                .andExpect(status().isOk())
                .andReturn().getResponse().getContentAsString();
        return om.readTree(res).get("accessToken").asText();
    }

    @Test
    void firstWorkingMilestone_ExactNumbers_LockImmutability_InternalEmployee_And_Isolation() throws Exception {
        String tokenA = registerTenant("MILE01", "admin@mile01.test");
        String tokenB = registerTenant("ISOL02", "admin@isol02.test");

        // 1. Create Client
        String clientRes = mvc.perform(post("/api/v1/customer/clients")
                        .header("Authorization", "Bearer " + tokenA)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(om.writeValueAsString(Map.of("code", "CL01", "name", "Horizon Logistics"))))
                .andExpect(status().isOk()).andReturn().getResponse().getContentAsString();
        String clientId = om.readTree(clientRes).get("id").asText();

        // 2. Create Contract (26 divisor)
        String contractRes = mvc.perform(post("/api/v1/contracts")
                        .header("Authorization", "Bearer " + tokenA)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(om.writeValueAsString(Map.of(
                                "clientId", clientId,
                                "contractNumber", "CNT-2026-01",
                                "title", "Facility Manpower",
                                "startDate", "2026-01-01",
                                "divisorDays", 26
                        ))))
                .andExpect(status().isOk()).andReturn().getResponse().getContentAsString();
        String contractId = om.readTree(contractRes).get("id").asText();

        // 3. Create Deployed Employee matching exact synthetic fixture:
        // divisor 26, salary 26000, billing 39000, OT pay 150, OT bill 200, extra cost 2300
        String empRes = mvc.perform(post("/api/v1/employees")
                        .header("Authorization", "Bearer " + tokenA)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(om.writeValueAsString(Map.ofEntries(
                                Map.entry("employeeCode", "EMP001"),
                                Map.entry("firstName", "Rohan"),
                                Map.entry("lastName", "Deshmukh"),
                                Map.entry("clientId", clientId),
                                Map.entry("contractId", contractId),
                                Map.entry("designation", "Technician"),
                                Map.entry("doj", "2026-01-01"),
                                Map.entry("monthlyGross", 26000),
                                Map.entry("monthlyBasic", 26000),
                                Map.entry("monthlyBillingRate", 39000),
                                Map.entry("extraEmployerCost", 2300),
                                Map.entry("otPayRate", 150),
                                Map.entry("otBillRate", 200),
                                Map.entry("salaryDivisor", 26),
                                Map.entry("panMasked", "ABCDE1234F"),
                                Map.entry("aadhaarMasked", "123456789012"),
                                Map.entry("bankAccountMasked", "112233445566")
                        ))))
                .andExpect(status().isOk()).andReturn().getResponse().getContentAsString();
        JsonNode empJson = om.readTree(empRes);
        String empId = empJson.get("id").asText();
        // Verify PII masking
        assertEquals("XXXXX234F", empJson.get("panMasked").asText());
        assertEquals("XXXX-XXXX-9012", empJson.get("aadhaarMasked").asText());
        assertEquals("XXXXXXXX5566", empJson.get("bankAccountMasked").asText());

        // 4. Create Internal Employee WITHOUT client
        String intEmpRes = mvc.perform(post("/api/v1/employees")
                        .header("Authorization", "Bearer " + tokenA)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(om.writeValueAsString(Map.of(
                                "employeeCode", "INT001",
                                "firstName", "Meera",
                                "lastName", "Kulkarni",
                                "designation", "HR Executive",
                                "doj", "2026-01-01",
                                "monthlyGross", 30000,
                                "monthlyBasic", 30000,
                                "salaryDivisor", 30
                        ))))
                .andExpect(status().isOk()).andReturn().getResponse().getContentAsString();
        JsonNode intEmpJson = om.readTree(intEmpRes);
        assertTrue(intEmpJson.get("internalOnly").asBoolean());
        String intEmpId = intEmpJson.get("id").asText();

        // 5. Add Addition 500 and Authorized Deduction 1800 for EMP001
        mvc.perform(post("/api/v1/employee-transactions")
                        .header("Authorization", "Bearer " + tokenA)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(om.writeValueAsString(Map.of(
                                "employeeId", empId, "txnCategory", "ADDITION", "txnType", "SPECIAL",
                                "name", "Allowance Addition", "periodYear", 2026, "periodMonth", 12,
                                "totalAmount", 500, "installmentAmount", 500, "authorized", true, "approvalStatus", "APPROVED"
                        ))))
                .andExpect(status().isOk());

        mvc.perform(post("/api/v1/employee-transactions")
                        .header("Authorization", "Bearer " + tokenA)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(om.writeValueAsString(Map.of(
                                "employeeId", empId, "txnCategory", "DEDUCTION", "txnType", "AUTHORIZED_TEST",
                                "name", "Authorized Deduction", "periodYear", 2026, "periodMonth", 12,
                                "totalAmount", 1800, "installmentAmount", 1800, "authorized", true, "approvalStatus", "APPROVED"
                        ))))
                .andExpect(status().isOk());

        // 6. Create & Approve Attendance: 24 paid days, 25 billable days, 2 OT hrs
        String attRes = mvc.perform(post("/api/v1/attendance")
                        .header("Authorization", "Bearer " + tokenA)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(om.writeValueAsString(Map.ofEntries(
                                Map.entry("employeeId", empId), Map.entry("clientId", clientId), Map.entry("contractId", contractId),
                                Map.entry("periodYear", 2026), Map.entry("periodMonth", 12), Map.entry("salaryDays", 26),
                                Map.entry("presentDays", 24), Map.entry("paidDays", 24), Map.entry("billableDays", 25),
                                Map.entry("otHours", 2), Map.entry("otBillHours", 2)
                        ))))
                .andExpect(status().isOk()).andReturn().getResponse().getContentAsString();
        String attId = om.readTree(attRes).get("id").asText();

        mvc.perform(post("/api/v1/attendance/" + attId + "/approve")
                        .header("Authorization", "Bearer " + tokenA))
                .andExpect(status().isOk());

        // Also approve internal employee attendance
        String intAttRes = mvc.perform(post("/api/v1/attendance")
                        .header("Authorization", "Bearer " + tokenA)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(om.writeValueAsString(Map.of(
                                "employeeId", intEmpId, "periodYear", 2026, "periodMonth", 12,
                                "salaryDays", 30, "presentDays", 30, "paidDays", 30, "billableDays", 0
                        ))))
                .andExpect(status().isOk()).andReturn().getResponse().getContentAsString();
        mvc.perform(post("/api/v1/attendance/" + om.readTree(intAttRes).get("id").asText() + "/approve")
                        .header("Authorization", "Bearer " + tokenA))
                .andExpect(status().isOk());

        // 7. Calculate Payroll Run
        String runRes = mvc.perform(post("/api/v1/payroll/calculate")
                        .header("Authorization", "Bearer " + tokenA)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(om.writeValueAsString(Map.of("year", 2026, "month", 12, "clientId", clientId))))
                .andExpect(status().isOk()).andReturn().getResponse().getContentAsString();
        String runId = om.readTree(runRes).get("id").asText();

        // 8. Fetch Paysheet & ASSERT EXACT MILESTONE MATH
        String detailRes = mvc.perform(get("/api/v1/payroll/runs/" + runId)
                        .header("Authorization", "Bearer " + tokenA))
                .andExpect(status().isOk()).andReturn().getResponse().getContentAsString();
        JsonNode ps = om.readTree(detailRes).get("paysheets").get(0);

        assertEquals(0, new BigDecimal("24000").compareTo(ps.get("earnedBasic").decimalValue()), "base must be 24000");
        assertEquals(0, new BigDecimal("300").compareTo(ps.get("otAmount").decimalValue()), "OT pay must be 300");
        assertEquals(0, new BigDecimal("24800").compareTo(ps.get("grossEarnings").decimalValue()), "gross must be 24800");
        assertEquals(0, new BigDecimal("23000").compareTo(ps.get("netSalary").decimalValue()), "net must be 23000");
        assertEquals(0, new BigDecimal("27100").compareTo(ps.get("totalCtc").decimalValue()), "cost must be 27100");
        assertEquals(0, new BigDecimal("37900").compareTo(ps.get("billingAmount").decimalValue()), "billing must be 37900");
        assertEquals(0, new BigDecimal("10800").compareTo(ps.get("directMargin").decimalValue()), "margin must be 10800");

        // 9. Approve, Lock & Publish
        mvc.perform(post("/api/v1/payroll/" + runId + "/approve").header("Authorization", "Bearer " + tokenA)).andExpect(status().isOk());
        mvc.perform(post("/api/v1/payroll/" + runId + "/lock").header("Authorization", "Bearer " + tokenA)).andExpect(status().isOk());
        mvc.perform(post("/api/v1/payroll/" + runId + "/publish").header("Authorization", "Bearer " + tokenA)).andExpect(status().isOk());

        // 10. Payment batch invariant: generating file must NOT mark salary PAID
        String batchRes = mvc.perform(post("/api/v1/payroll/" + runId + "/payment-batch")
                        .header("Authorization", "Bearer " + tokenA))
                .andExpect(status().isOk()).andReturn().getResponse().getContentAsString();
        JsonNode batchJson = om.readTree(batchRes);
        assertEquals("GENERATED", batchJson.get("status").asText());
        String afterBatchRun = mvc.perform(get("/api/v1/payroll/runs/" + runId)
                        .header("Authorization", "Bearer " + tokenA)).andReturn().getResponse().getContentAsString();
        assertEquals("UNPAID", om.readTree(afterBatchRun).get("run").get("paymentStatus").asText());

        // 11. Revise contract AFTER lock & assert locked paysheet UNCHANGED
        mvc.perform(post("/api/v1/contracts/" + contractId + "/revise")
                        .header("Authorization", "Bearer " + tokenA)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(om.writeValueAsString(Map.of(
                                "effectiveFrom", "2026-12-15",
                                "newMonthlyGross", 35000,
                                "newBillingRate", 50000,
                                "reason", "Post-lock revision test"
                        ))))
                .andExpect(status().isOk());

        String postRevRun = mvc.perform(get("/api/v1/payroll/runs/" + runId)
                        .header("Authorization", "Bearer " + tokenA)).andReturn().getResponse().getContentAsString();
        JsonNode postRevPs = om.readTree(postRevRun).get("paysheets").get(0);
        assertEquals(0, new BigDecimal("24800").compareTo(postRevPs.get("grossEarnings").decimalValue()), "locked gross must remain 24800");
        assertEquals(0, new BigDecimal("37900").compareTo(postRevPs.get("billingAmount").decimalValue()), "locked billing must remain 37900");

        // 12. Preview & Generate separate Invoice
        String invPreview = mvc.perform(post("/api/v1/invoices/preview")
                        .header("Authorization", "Bearer " + tokenA)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(om.writeValueAsString(Map.of("clientId", clientId, "year", 2026, "month", 12, "gstRate", 18))))
                .andExpect(status().isOk()).andReturn().getResponse().getContentAsString();
        assertEquals(0, new BigDecimal("37900").compareTo(new BigDecimal(om.readTree(invPreview).get("taxableValue").asText())));

        // 13. Compliance unverified production filing block
        mvc.perform(post("/api/v1/compliance/generate-package?year=2026&month=12&productionFiling=true")
                        .header("Authorization", "Bearer " + tokenA))
                .andExpect(status().isBadRequest());

        // 14. Cross-Tenant Isolation Check: Tenant B must NOT see Tenant A's employee or payroll run
        mvc.perform(get("/api/v1/employees/" + empId)
                        .header("Authorization", "Bearer " + tokenB))
                .andExpect(status().isNotFound());
        mvc.perform(get("/api/v1/payroll/runs/" + runId)
                        .header("Authorization", "Bearer " + tokenB))
                .andExpect(status().isNotFound());
    }

    @Test
    void pdfSplitterValidatesPageCountAndDuplicateCollisions() throws Exception {
        String token = registerTenant("PDF01", "admin@pdf01.test");
        byte[] twoPagePdf;
        try (PDDocument doc = new PDDocument(); ByteArrayOutputStream baos = new ByteArrayOutputStream()) {
            doc.addPage(new PDPage());
            doc.addPage(new PDPage());
            doc.save(baos);
            twoPagePdf = baos.toByteArray();
        }
        MockMultipartFile file = new MockMultipartFile("file", "bundle.pdf", "application/pdf", twoPagePdf);

        // Reject duplicate names
        mvc.perform(multipart("/api/v1/documents/split-pdf")
                        .file(file).param("names", "Alice", "Alice").param("pagesPerEmployee", "1")
                        .header("Authorization", "Bearer " + token))
                .andExpect(status().isConflict());

        // Reject page count mismatch
        mvc.perform(multipart("/api/v1/documents/split-pdf")
                        .file(file).param("names", "Alice").param("pagesPerEmployee", "5")
                        .header("Authorization", "Bearer " + token))
                .andExpect(status().isBadRequest());

        // Valid split returns ZIP
        mvc.perform(multipart("/api/v1/documents/split-pdf")
                        .file(file).param("names", "Alice", "Bob").param("pagesPerEmployee", "1")
                        .header("Authorization", "Bearer " + token))
                .andExpect(status().isOk())
                .andExpect(header().string("Content-Disposition", org.hamcrest.Matchers.containsString("split_documents.zip")));
    }
}
