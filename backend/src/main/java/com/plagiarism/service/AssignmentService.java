package com.plagiarism.service;

import com.plagiarism.entity.Assignment;

import java.util.List;

public interface AssignmentService {
    Assignment findById(Long id);
    List<Assignment> findByUserId(Long userId);
    List<Assignment> findByStatus(Integer status);
    boolean save(Assignment assignment);
    int update(Assignment assignment);
    int delete(Long id);
    List<Assignment> findAll();
    Assignment publishAssignment(Long id);
    Assignment closeAssignment(Long id);
}