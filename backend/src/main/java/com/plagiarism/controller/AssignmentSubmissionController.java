package com.plagiarism.controller;

import com.plagiarism.entity.AssignmentSubmission;
import com.plagiarism.service.AssignmentSubmissionService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/assignment-submission")
public class AssignmentSubmissionController {
    @Autowired
    private AssignmentSubmissionService submissionService;

    @PostMapping("/submit")
    public AssignmentSubmission submitAssignment(@RequestBody AssignmentSubmission submission) {
        submission.setSubmitTime(java.time.LocalDateTime.now());
        submissionService.save(submission);
        return submission;
    }

    @GetMapping("/assignment/{assignmentId}")
    public List<AssignmentSubmission> getSubmissionsByAssignment(@PathVariable Long assignmentId) {
        return submissionService.findByAssignmentId(assignmentId);
    }

    @GetMapping("/user/{userId}")
    public List<AssignmentSubmission> getSubmissionsByUser(@PathVariable Long userId) {
        return submissionService.findByUserId(userId);
    }

    @PostMapping("/grade")
    public AssignmentSubmission gradeSubmission(@RequestBody AssignmentSubmission submission) {
        submission.setUpdateTime(java.time.LocalDateTime.now());
        submissionService.update(submission);
        return submission;
    }

    @DeleteMapping("/{id}")
    public int deleteSubmission(@PathVariable Long id) {
        return submissionService.delete(id);
    }
}