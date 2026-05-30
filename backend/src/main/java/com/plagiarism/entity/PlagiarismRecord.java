package com.plagiarism.entity;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@TableName("plagiarism_record")
public class PlagiarismRecord {
    private Long id;
    private Long assignmentId; // 作业ID
    private Long userId; // 提交者ID
    private String similarity; // 相似度
    private String result; // 查重结果
    private String details; // 详细信息
    private LocalDateTime createTime;
    private LocalDateTime updateTime;
    private Integer isDeleted = 0;
}