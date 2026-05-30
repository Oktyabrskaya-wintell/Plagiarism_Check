package com.plagiarism.controller;

import com.plagiarism.entity.Assignment;
import com.plagiarism.service.AssignmentService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/assignment")
public class AssignmentController {
    @Autowired
    private AssignmentService assignmentService;

    @PostMapping("/create")
    public Assignment createAssignment(@RequestBody Assignment assignment) {
        assignment.setCreateTime(java.time.LocalDateTime.now());
        assignment.setUpdateTime(java.time.LocalDateTime.now());
        assignmentService.save(assignment);
        return assignment;
    }

    @GetMapping("/{id}")
    public Assignment getAssignment(@PathVariable Long id) {
        return assignmentService.findById(id);
    }

    @GetMapping("/user/{userId}")
    public List<Assignment> getAssignmentsByUser(@PathVariable Long userId) {
        return assignmentService.findByUserId(userId);
    }

    @GetMapping("/all")
    public List<Assignment> getAllAssignments() {
        return assignmentService.findAll();
    }

    @PostMapping("/update")
    public Assignment updateAssignment(@RequestBody Assignment assignment) {
        assignment.setUpdateTime(java.time.LocalDateTime.now());
        assignmentService.update(assignment);
        return assignment;
    }

    @PostMapping("/publish/{id}")
    public Assignment publishAssignment(@PathVariable Long id) {
        return assignmentService.publishAssignment(id);
    }

    @PostMapping("/close/{id}")
    public Assignment closeAssignment(@PathVariable Long id) {
        return assignmentService.closeAssignment(id);
    }

    @GetMapping("/status/{status}")
    public List<Assignment> getAssignmentsByStatus(@PathVariable Integer status) {
        return assignmentService.findByStatus(status);
    }
}