package com.plagiarism.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.plagiarism.dao.AssignmentSubmissionMapper;
import com.plagiarism.entity.AssignmentSubmission;
import com.plagiarism.service.AssignmentSubmissionService;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class AssignmentSubmissionServiceImpl extends ServiceImpl<AssignmentSubmissionMapper, AssignmentSubmission> implements AssignmentSubmissionService {

    @Override
    public AssignmentSubmission findByAssignmentAndUser(Long assignmentId, Long userId) {
        QueryWrapper<AssignmentSubmission> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("assignment_id", assignmentId)
                   .eq("user_id", userId);
        return getOne(queryWrapper);
    }

    @Override
    public List<AssignmentSubmission> findByAssignmentId(Long assignmentId) {
        QueryWrapper<AssignmentSubmission> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("assignment_id", assignmentId);
        return list(queryWrapper);
    }

    @Override
    public List<AssignmentSubmission> findByUserId(Long userId) {
        QueryWrapper<AssignmentSubmission> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("user_id", userId);
        return list(queryWrapper);
    }

    @Override
    public boolean save(AssignmentSubmission submission) {
        submission.setSubmitTime(java.time.LocalDateTime.now());
        return super.save(submission);
    }

    @Override
    public int update(AssignmentSubmission submission) {
        submission.setUpdateTime(java.time.LocalDateTime.now());
        return updateById(submission) ? 1 : 0;
    }

    @Override
    public int delete(Long id) {
        return removeById(id) ? 1 : 0;
    }
}