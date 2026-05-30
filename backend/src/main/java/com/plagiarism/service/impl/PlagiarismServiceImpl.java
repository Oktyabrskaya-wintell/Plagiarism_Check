package com.plagiarism.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.plagiarism.dao.PlagiarismRecordMapper;
import com.plagiarism.entity.PlagiarismRecord;
import com.plagiarism.service.PlagiarismService;
import com.plagiarism.utils.CodeSimilarityUtils;
import com.plagiarism.utils.TextSimilarityUtils;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class PlagiarismServiceImpl extends ServiceImpl<PlagiarismRecordMapper, PlagiarismRecord> implements PlagiarismService {

    @Override
    public PlagiarismRecord checkTextSimilarity(String text1, String text2) {
        double similarity = TextSimilarityUtils.calculateTextSimilarity(text1, text2);
        PlagiarismRecord record = new PlagiarismRecord();
        record.setSimilarity(String.valueOf(similarity));
        record.setResult(similarity > 0.7 ? "疑似抄袭" : "未发现抄袭");
        record.setDetails("文本相似度分析结果 - 使用SimHash + MinHash算法");
        return record;
    }

    @Override
    public PlagiarismRecord checkCodeSimilarity(String code1, String code2, String language) {
        double similarity = CodeSimilarityUtils.calculateCodeSimilarity(code1, code2, language);
        PlagiarismRecord record = new PlagiarismRecord();
        record.setSimilarity(String.valueOf(similarity));
        record.setResult(similarity > 0.7 ? "疑似抄袭" : "未发现抄袭");
        record.setDetails("代码相似度分析结果 - 使用ANTLR语法树解析 + 编辑距离算法");
        return record;
    }

    @Override
    public List<PlagiarismRecord> findByAssignmentId(Long assignmentId) {
        QueryWrapper<PlagiarismRecord> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("assignment_id", assignmentId);
        return list(queryWrapper);
    }

    @Override
    public boolean save(PlagiarismRecord record) {
        return super.save(record);
    }
}