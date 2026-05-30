package com.plagiarism.entity;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;
import java.util.List;

@Data
@TableName("plagiarism_report")
public class PlagiarismReport {
    private Long id;
    private Long assignmentId; // 作业ID
    private Long userId; // 用户ID
    private Long plagiarismRecordId; // 查重记录ID
    private String similarity; // 相似度
    private String result; // 查重结果
    private List<String> matchedTexts; // 匹配的文本片段
    private String reportType; // 报告类型：PDF/Excel
    private LocalDateTime generateTime;
    private LocalDateTime updateTime;
    private Integer isDeleted = 0;
}