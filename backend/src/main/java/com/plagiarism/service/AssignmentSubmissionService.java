package com.plagiarism.service;

import com.plagiarism.entity.AssignmentSubmission;

import java.util.List;

public interface AssignmentSubmissionService {
    AssignmentSubmission findByAssignmentAndUser(Long assignmentId, Long userId);
    List<AssignmentSubmission> findByAssignmentId(Long assignmentId);
    List<AssignmentSubmission> findByUserId(Long userId);
    boolean save(AssignmentSubmission submission);
    int update(AssignmentSubmission submission);
    int delete(Long id);
}