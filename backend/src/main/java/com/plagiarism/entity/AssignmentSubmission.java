package com.plagiarism.entity;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@TableName("assignment_submission")
public class AssignmentSubmission {
    private Long id;
    private Long assignmentId; // 作业ID
    private Long userId; // 提交者ID
    private String content; // 作业内容（文本或代码）
    private String fileType; // 文件类型
    private String fileName; // 文件名
    private Integer score; // 得分
    private String feedback; // 教师反馈
    private Integer status; // 0:未批改, 1:已批改, 2:已评分
    private LocalDateTime submitTime;
    private LocalDateTime updateTime;
    private Integer isDeleted = 0;
}