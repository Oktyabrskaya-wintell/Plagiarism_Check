package com.plagiarism.controller;

import com.plagiarism.entity.PlagiarismRecord;
import com.plagiarism.service.PlagiarismService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/plagiarism")
public class PlagiarismController {
    @Autowired
    private PlagiarismService plagiarismService;

    @PostMapping("/text")
    public PlagiarismRecord checkTextSimilarity(@RequestBody TextComparisonRequest request) {
        return plagiarismService.checkTextSimilarity(request.getText1(), request.getText2());
    }

    @PostMapping("/code")
    public PlagiarismRecord checkCodeSimilarity(@RequestBody CodeComparisonRequest request) {
        return plagiarismService.checkCodeSimilarity(request.getCode1(), request.getCode2(), request.getLanguage());
    }

    @GetMapping("/assignment/{assignmentId}")
    public List<PlagiarismRecord> getPlagiarismRecords(@PathVariable Long assignmentId) {
        return plagiarismService.findByAssignmentId(assignmentId);
    }

    @PostMapping("/record")
    public PlagiarismRecord savePlagiarismRecord(@RequestBody PlagiarismRecord record) {
        plagiarismService.save(record);
        return record;
    }
}

class TextComparisonRequest {
    private String text1;
    private String text2;

    // getters and setters
    public String getText1() { return text1; }
    public void setText1(String text1) { this.text1 = text1; }
    public String getText2() { return text2; }
    public void setText2(String text2) { this.text2 = text2; }
}

class CodeComparisonRequest {
    private String code1;
    private String code2;
    private String language;

    // getters and setters
    public String getCode1() { return code1; }
    public void setCode1(String code1) { this.code1 = code1; }
    public String getCode2() { return code2; }
    public void setCode2(String code2) { this.code2 = code2; }
    public String getLanguage() { return language; }
    public void setLanguage(String language) { this.language = language; }
}