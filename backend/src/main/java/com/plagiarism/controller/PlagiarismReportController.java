package com.plagiarism.controller;

import com.plagiarism.entity.PlagiarismRecord;
import com.plagiarism.entity.PlagiarismReport;
import com.plagiarism.service.PlagiarismReportService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.nio.charset.StandardCharsets;
import java.util.List;
import java.net.URLEncoder;

@RestController
@RequestMapping("/api/plagiarism-report")
public class PlagiarismReportController {
    @Autowired
    private PlagiarismReportService reportService;

    @PostMapping("/create")
    public PlagiarismReport createReport(@RequestBody PlagiarismReport report) {
        return reportService.createReport(report);
    }

    @GetMapping("/assignment/{assignmentId}")
    public List<PlagiarismReport> getReportsByAssignment(@PathVariable Long assignmentId) {
        return reportService.findByAssignmentId(assignmentId);
    }

    @GetMapping("/user/{userId}")
    public List<PlagiarismReport> getReportsByUser(@PathVariable Long userId) {
        return reportService.findByUserId(userId);
    }

    @GetMapping("/pdf/{reportId}")
    public ResponseEntity<byte[]> getPdfReport(@PathVariable Long reportId) {
        byte[] pdfContent = reportService.generatePdfReport(reportId);
        if (pdfContent == null) {
            return ResponseEntity.notFound().build();
        }

        String filename = "查重报告_" + reportId + ".pdf";
        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=" + URLEncoder.encode(filename, StandardCharsets.UTF_8))
                .contentType(MediaType.APPLICATION_PDF)
                .body(pdfContent);
    }

    @GetMapping("/excel/{reportId}")
    public ResponseEntity<byte[]> getExcelReport(@PathVariable Long reportId) {
        byte[] excelContent = reportService.generateExcelReport(reportId);
        if (excelContent == null) {
            return ResponseEntity.notFound().build();
        }

        String filename = "查重报告_" + reportId + ".xlsx";
        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=" + URLEncoder.encode(filename, StandardCharsets.UTF_8))
                .contentType(MediaType.parseMediaType("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet"))
                .body(excelContent);
    }

    @DeleteMapping("/{id}")
    public int deleteReport(@PathVariable Long id) {
        return reportService.delete(id);
    }
}