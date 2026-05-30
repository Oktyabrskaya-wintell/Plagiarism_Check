package com.plagiarism.entity;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@TableName("trace_record")
public class TraceRecord {
    private Long id;
    private Long assignmentId; // 作业ID
    private Long userId; // 操作用户ID
    private String operation; // 操作类型：提交、修改、查重等
    private String details; // 操作详情
    private String hash; // 数据哈希值
    private LocalDateTime createTime;
    private LocalDateTime updateTime;
    private Integer isDeleted = 0;
}