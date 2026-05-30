package com.plagiarism.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.plagiarism.dao.PlagiarismReportMapper;
import com.plagiarism.entity.PlagiarismReport;
import com.plagiarism.service.PlagiarismReportService;
import com.plagiarism.utils.PdfUtils;
import com.plagiarism.utils.ExcelUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class PlagiarismReportServiceImpl extends ServiceImpl<PlagiarismReportMapper, PlagiarismReport> implements PlagiarismReportService {
    @Autowired
    private PdfUtils pdfUtils;
    @Autowired
    private ExcelUtils excelUtils;

    @Override
    public PlagiarismReport createReport(PlagiarismReport report) {
        report.setGenerateTime(LocalDateTime.now());
        report.setUpdateTime(LocalDateTime.now());
        super.save(report);
        return report;
    }

    @Override
    public List<PlagiarismReport> findByAssignmentId(Long assignmentId) {
        List<PlagiarismReport> reports = lambdaQuery()
                .eq(PlagiarismReport::getAssignmentId, assignmentId)
                .eq(PlagiarismReport::getIsDeleted, 0)
                .orderByDesc(PlagiarismReport::getGenerateTime)
                .list();
        return reports;
    }

    @Override
    public List<PlagiarismReport> findByUserId(Long userId) {
        List<PlagiarismReport> reports = lambdaQuery()
                .eq(PlagiarismReport::getUserId, userId)
                .eq(PlagiarismReport::getIsDeleted, 0)
                .orderByDesc(PlagiarismReport::getGenerateTime)
                .list();
        return reports;
    }

    @Override
    public byte[] generatePdfReport(Long reportId) {
        PlagiarismReport report = getById(reportId);
        if (report == null) {
            return null;
        }

        String content = generateReportContent(report);
        return pdfUtils.generatePdf(content);
    }

    @Override
    public byte[] generateExcelReport(Long reportId) {
        PlagiarismReport report = getById(reportId);
        if (report == null) {
            return null;
        }

        String[] headers = {"相似度", "查重结果", "匹配文本", "生成时间"};
        String[][] data = new String[1][4];
        data[0][0] = report.getSimilarity();
        data[0][1] = report.getResult();
        data[0][2] = report.getMatchedTexts() != null ? String.join(", ", report.getMatchedTexts()) : "";
        data[0][3] = report.getGenerateTime().toString();

        return excelUtils.generateExcel("查重报告", headers, data);
    }

    @Override
    public int delete(Long id) {
        PlagiarismReport report = getById(id);
        if (report != null) {
            report.setIsDeleted(1);
            report.setUpdateTime(LocalDateTime.now());
            return updateById(report) ? 1 : 0;
        }
        return 0;
    }

    private String generateReportContent(PlagiarismReport report) {
        StringBuilder content = new StringBuilder();
        content.append("=== 作业查重报告 ===\n\n");
        content.append("作业ID: ").append(report.getAssignmentId()).append("\n");
        content.append("相似度: ").append(report.getSimilarity()).append("\n");
        content.append("查重结果: ").append(report.getResult()).append("\n");
        content.append("生成时间: ").append(report.getGenerateTime()).append("\n\n");
        content.append("匹配文本片段:\n");

        if (report.getMatchedTexts() != null) {
            for (int i = 0; i < report.getMatchedTexts().size(); i++) {
                content.append((i + 1)).append(". ").append(report.getMatchedTexts().get(i)).append("\n");
            }
        }

        content.append("\n=== 查重报告结束 ===");
        return content.toString();
    }
}