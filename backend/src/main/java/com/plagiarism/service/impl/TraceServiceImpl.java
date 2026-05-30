package com.plagiarism.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.plagiarism.dao.TraceRecordMapper;
import com.plagiarism.entity.TraceRecord;
import com.plagiarism.service.TraceService;
import com.plagiarism.utils.BlockchainUtils;
import org.springframework.stereotype.Service;

import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.List;

@Service
public class TraceServiceImpl extends ServiceImpl<TraceRecordMapper, TraceRecord> implements TraceService {
    private final BlockchainUtils.TraceRecorder traceRecorder;

    public TraceServiceImpl() {
        // 初始化轻量级区块链，难度为2
        this.traceRecorder = new BlockchainUtils.TraceRecorder(2);
    }

    @Override
    public TraceRecord recordOperation(Long assignmentId, Long userId, String operation, String details) {
        // 记录操作到区块链
        String operationData = operation + "|" + details + "|" + assignmentId + "|" + userId;
        traceRecorder.recordOperation(operation, operationData);

        // 创建溯源记录
        TraceRecord record = new TraceRecord();
        record.setAssignmentId(assignmentId);
        record.setUserId(userId);
        record.setOperation(operation);
        record.setDetails(details);
        record.setHash(traceRecorder.getTraceChain().get(traceRecorder.getTraceChain().size() - 1).getHash());
        super.save(record);
        return record;
    }

    @Override
    public List<TraceRecord> findByAssignmentId(Long assignmentId) {
        QueryWrapper<TraceRecord> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("assignment_id", assignmentId);
        queryWrapper.orderByAsc("create_time");
        return list(queryWrapper);
    }

    @Override
    public String generateHash(String data) {
        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            byte[] hashBytes = digest.digest(data.getBytes());
            StringBuilder hexString = new StringBuilder();
            for (byte b : hashBytes) {
                String hex = Integer.toHexString(0xff & b);
                if (hex.length() == 1) hexString.append('0');
                hexString.append(hex);
            }
            return hexString.toString();
        } catch (NoSuchAlgorithmException e) {
            throw new RuntimeException("哈希计算失败", e);
        }
    }

    /**
     * 验证溯源记录的完整性
     */
    public boolean verifyTrace(Long assignmentId, String expectedHash) {
        return traceRecorder.isTraceValid() &&
               traceRecorder.getTraceChain().get(traceRecorder.getTraceChain().size() - 1).getHash().equals(expectedHash);
    }

    /**
     * 获取完整的溯源链
     */
    public List<BlockchainUtils.Block> getTraceChain() {
        return traceRecorder.getTraceChain();
    }
}
