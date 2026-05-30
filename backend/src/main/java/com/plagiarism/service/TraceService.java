package com.plagiarism.service;

import com.plagiarism.entity.TraceRecord;

import java.util.List;

public interface TraceService {
    TraceRecord recordOperation(Long assignmentId, Long userId, String operation, String details);
    List<TraceRecord> findByAssignmentId(Long assignmentId);
    String generateHash(String data);
}