package com.workpulse.document;

import com.workpulse.common.ApiException;
import com.workpulse.common.TenantContext;
import com.workpulse.payroll.PayrollEngineService;
import org.apache.pdfbox.Loader;
import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.pdmodel.PDPage;
import org.apache.pdfbox.pdmodel.PDPageContentStream;
import org.apache.pdfbox.pdmodel.font.PDType1Font;
import org.apache.pdfbox.pdmodel.font.Standard14Fonts;
import org.apache.poi.xssf.streaming.SXSSFWorkbook;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.ByteArrayOutputStream;
import java.util.*;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.zip.ZipEntry;
import java.util.zip.ZipOutputStream;

@RestController
@RequestMapping("/api/v1/documents")
public class DocumentController {

    private final PayrollEngineService.PaysheetRepo paysheetRepo;

    public DocumentController(PayrollEngineService.PaysheetRepo paysheetRepo) {
        this.paysheetRepo = paysheetRepo;
    }

    public record RenderReq(String templateText, Map<String, String> variables) {}

    @PostMapping("/generate")
    public ResponseEntity<byte[]> generateLetterPdf(@RequestBody RenderReq req) {
        String rendered = req.templateText() == null ? "" : req.templateText();
        if (req.variables() != null) {
            for (var e : req.variables().entrySet()) {
                rendered = rendered.replace("{{" + e.getKey() + "}}", e.getValue() != null ? e.getValue() : "");
            }
        }
        Matcher m = Pattern.compile("\\{\\{([^}]+)}}").matcher(rendered);
        if (m.find()) {
            throw ApiException.badRequest("UNRESOLVED_VARIABLE", "Unresolved template variable: {{" + m.group(1) + "}}");
        }
        try (PDDocument doc = new PDDocument(); ByteArrayOutputStream baos = new ByteArrayOutputStream()) {
            PDPage page = new PDPage();
            doc.addPage(page);
            try (PDPageContentStream cs = new PDPageContentStream(doc, page)) {
                cs.beginText();
                cs.setFont(new PDType1Font(Standard14Fonts.FontName.HELVETICA), 11);
                cs.setLeading(16f);
                cs.newLineAtOffset(50, 740);
                for (String line : rendered.split("\\r?\\n")) {
                    cs.showText(line.replaceAll("[^\\x20-\\x7E]", "?"));
                    cs.newLine();
                }
                cs.endText();
            }
            doc.save(baos);
            return ResponseEntity.ok()
                    .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=document.pdf")
                    .contentType(MediaType.APPLICATION_PDF)
                    .body(baos.toByteArray());
        } catch (Exception e) {
            throw new RuntimeException("PDF generation failed", e);
        }
    }

    @PostMapping("/split-pdf")
    public ResponseEntity<byte[]> splitPdf(
            @RequestParam("file") MultipartFile pdfFile,
            @RequestParam("names") List<String> names,
            @RequestParam(defaultValue = "5") int pagesPerEmployee) {
        if (pagesPerEmployee <= 0) {
            throw ApiException.badRequest("INVALID_PAGES", "pagesPerEmployee must be > 0");
        }
        Set<String> seen = new HashSet<>();
        for (String n : names) {
            String safe = n.trim();
            if (!seen.add(safe.toLowerCase())) {
                throw ApiException.conflict("DUPLICATE_NAME_COLLISION", "Duplicate employee name requires collision resolution: " + safe);
            }
        }
        try (PDDocument src = Loader.loadPDF(pdfFile.getBytes()); ByteArrayOutputStream zipOut = new ByteArrayOutputStream(); ZipOutputStream zos = new ZipOutputStream(zipOut)) {
            int expectedPages = names.size() * pagesPerEmployee;
            if (src.getNumberOfPages() != expectedPages) {
                throw ApiException.badRequest("PAGE_COUNT_MISMATCH",
                        "PDF has " + src.getNumberOfPages() + " pages, expected " + expectedPages + " for " + names.size() + " employees x " + pagesPerEmployee + " pages");
            }
            StringBuilder manifest = new StringBuilder("employee_name,filename,start_page,end_page\n");
            for (int i = 0; i < names.size(); i++) {
                String safeName = names.get(i).replaceAll("[\\\\/:*?\"<>|]", "_").trim();
                String filename = safeName + ".pdf";
                int start = i * pagesPerEmployee;
                int end = start + pagesPerEmployee;
                try (PDDocument chunk = new PDDocument(); ByteArrayOutputStream pdfBytes = new ByteArrayOutputStream()) {
                    for (int p = start; p < end; p++) {
                        chunk.addPage(src.getPage(p));
                    }
                    chunk.save(pdfBytes);
                    zos.putNextEntry(new ZipEntry(filename));
                    zos.write(pdfBytes.toByteArray());
                    zos.closeEntry();
                    manifest.append(String.format("%s,%s,%d,%d\n", safeName, filename, start + 1, end));
                }
            }
            zos.putNextEntry(new ZipEntry("manifest.csv"));
            zos.write(manifest.toString().getBytes());
            zos.closeEntry();
            zos.finish();
            return ResponseEntity.ok()
                    .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=split_documents.zip")
                    .contentType(MediaType.APPLICATION_OCTET_STREAM)
                    .body(zipOut.toByteArray());
        } catch (ApiException ae) {
            throw ae;
        } catch (Exception e) {
            throw new RuntimeException("PDF split failed", e);
        }
    }

    @GetMapping("/export/paysheets-xlsx")
    public ResponseEntity<byte[]> exportPaysheetsExcel(@RequestParam UUID runId) {
        UUID tenantId = TenantContext.requireTenantId();
        var sheets = paysheetRepo.findByTenantIdAndPayrollRunIdOrderBySerialNoAsc(tenantId, runId);
        try (SXSSFWorkbook wb = new SXSSFWorkbook(100); ByteArrayOutputStream baos = new ByteArrayOutputStream()) {
            var sh = wb.createSheet("Paysheets");
            String[] headers = {
                    "Serial", "Emp Code", "Employee Name", "Client", "Designation", "Paid Days",
                    "Billable Days", "OT Hours", "Earned Basic", "OT Pay", "Additions", "Gross Earnings",
                    "Employee PF", "Employee ESIC", "PT", "Other Deductions", "Total Deductions",
                    "Net Salary", "Total CTC", "Billing Amount", "Direct Margin", "Approval", "Payment"
            };
            var hRow = sh.createRow(0);
            for (int c = 0; c < headers.length; c++) hRow.createCell(c).setCellValue(headers[c]);
            int rIdx = 1;
            for (var s : sheets) {
                var row = sh.createRow(rIdx++);
                row.createCell(0).setCellValue(s.getSerialNo());
                row.createCell(1).setCellValue(s.getEmployeeCode());
                row.createCell(2).setCellValue(s.getEmployeeName());
                row.createCell(3).setCellValue(s.getClientName() != null ? s.getClientName() : "INTERNAL");
                row.createCell(4).setCellValue(s.getDesignation() != null ? s.getDesignation() : "");
                row.createCell(5).setCellValue(s.getPaidDays().doubleValue());
                row.createCell(6).setCellValue(s.getBillableDays().doubleValue());
                row.createCell(7).setCellValue(s.getOtHours().doubleValue());
                row.createCell(8).setCellValue(s.getEarnedBasic().doubleValue());
                row.createCell(9).setCellValue(s.getOtAmount().doubleValue());
                row.createCell(10).setCellValue(s.getOtherAdditions().doubleValue());
                row.createCell(11).setCellValue(s.getGrossEarnings().doubleValue());
                row.createCell(12).setCellValue(s.getEmployeePf().doubleValue());
                row.createCell(13).setCellValue(s.getEmployeeEsic().doubleValue());
                row.createCell(14).setCellValue(s.getPt().doubleValue());
                row.createCell(15).setCellValue(s.getOtherDeductions().doubleValue());
                row.createCell(16).setCellValue(s.getTotalDeductions().doubleValue());
                row.createCell(17).setCellValue(s.getNetSalary().doubleValue());
                row.createCell(18).setCellValue(s.getTotalCtc().doubleValue());
                row.createCell(19).setCellValue(s.getBillingAmount().doubleValue());
                row.createCell(20).setCellValue(s.getDirectMargin().doubleValue());
                row.createCell(21).setCellValue(s.getApprovalStatus());
                row.createCell(22).setCellValue(s.getPaymentStatus());
            }
            wb.write(baos);
            return ResponseEntity.ok()
                    .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=paysheets.xlsx")
                    .contentType(MediaType.parseMediaType("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet"))
                    .body(baos.toByteArray());
        } catch (Exception e) {
            throw new RuntimeException("Excel export failed", e);
        }
    }
}
