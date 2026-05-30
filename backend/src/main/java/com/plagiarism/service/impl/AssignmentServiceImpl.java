package com.plagiarism.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.plagiarism.dao.AssignmentMapper;
import com.plagiarism.entity.Assignment;
import com.plagiarism.service.AssignmentService;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class AssignmentServiceImpl extends ServiceImpl<AssignmentMapper, Assignment> implements AssignmentService {
    @Override
    public Assignment findById(Long id) {
        return getById(id);
    }

    @Override
    public List<Assignment> findByUserId(Long userId) {
        QueryWrapper<Assignment> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("user_id", userId);
        return list(queryWrapper);
    }

    @Override
    public List<Assignment> findByStatus(Integer status) {
        QueryWrapper<Assignment> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("status", status);
        return list(queryWrapper);
    }

    @Override
    public boolean save(Assignment assignment) {
        assignment.setCreateTime(java.time.LocalDateTime.now());
        assignment.setUpdateTime(java.time.LocalDateTime.now());
        assignment.setStatus(0); // 默认未发布状态
        return super.save(assignment);
    }

    @Override
    public int update(Assignment assignment) {
        assignment.setUpdateTime(java.time.LocalDateTime.now());
        return updateById(assignment) ? 1 : 0;
    }

    @Override
    public int delete(Long id) {
        return removeById(id) ? 1 : 0;
    }

    @Override
    public List<Assignment> findAll() {
        return list();
    }

    @Override
    public Assignment publishAssignment(Long id) {
        Assignment assignment = getById(id);
        if (assignment != null) {
            assignment.setStatus(1); // 已发布状态
            assignment.setUpdateTime(java.time.LocalDateTime.now());
            updateById(assignment);
        }
        return assignment;
    }

    @Override
    public Assignment closeAssignment(Long id) {
        Assignment assignment = getById(id);
        if (assignment != null) {
            assignment.setStatus(2); // 已截止状态
            assignment.setUpdateTime(java.time.LocalDateTime.now());
            updateById(assignment);
        }
        return assignment;
    }
}