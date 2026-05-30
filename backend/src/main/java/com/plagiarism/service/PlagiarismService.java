package com.plagiarism.service;

import com.plagiarism.entity.PlagiarismRecord;

import java.util.List;

public interface PlagiarismService {
    PlagiarismRecord checkTextSimilarity(String text1, String text2);
    PlagiarismRecord checkCodeSimilarity(String code1, String code2, String language);
    List<PlagiarismRecord> findByAssignmentId(Long assignmentId);
    boolean save(PlagiarismRecord record);
}