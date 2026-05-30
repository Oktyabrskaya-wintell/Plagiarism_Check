package com.plagiarism.service;

import com.plagiarism.entity.PlagiarismReport;

import java.util.List;

public interface PlagiarismReportService {
    PlagiarismReport createReport(PlagiarismReport report);
    List<PlagiarismReport> findByAssignmentId(Long assignmentId);
    List<PlagiarismReport> findByUserId(Long userId);
    byte[] generatePdfReport(Long reportId);
    byte[] generateExcelReport(Long reportId);
    int delete(Long id);
}