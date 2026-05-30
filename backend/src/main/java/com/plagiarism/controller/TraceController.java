package com.plagiarism.controller;

import com.plagiarism.entity.TraceRecord;
import com.plagiarism.service.TraceService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/trace")
public class TraceController {
    @Autowired
    private TraceService traceService;

    @PostMapping("/record")
    public TraceRecord recordOperation(@RequestBody TraceRecordRequest request) {
        return traceService.recordOperation(request.getAssignmentId(), request.getUserId(),
                                       request.getOperation(), request.getDetails());
    }

    @GetMapping("/assignment/{assignmentId}")
    public List<TraceRecord> getTraceRecords(@PathVariable Long assignmentId) {
        return traceService.findByAssignmentId(assignmentId);
    }
}

class TraceRecordRequest {
    private Long assignmentId;
    private Long userId;
    private String operation;
    private String details;

    // getters and setters
    public Long getAssignmentId() { return assignmentId; }
    public void setAssignmentId(Long assignmentId) { this.assignmentId = assignmentId; }
    public Long getUserId() { return userId; }
    public void setUserId(Long userId) { this.userId = userId; }
    public String getOperation() { return operation; }
    public void setOperation(String operation) { this.operation = operation; }
    public String getDetails() { return details; }
    public void setDetails(String details) { this.details = details; }
}