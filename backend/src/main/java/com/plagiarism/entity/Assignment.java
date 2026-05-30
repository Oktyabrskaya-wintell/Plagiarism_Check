package com.plagiarism.entity;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@TableName("assignment")
public class Assignment {
    private Long id;
    private Long userId; // 发布者ID
    private String title;
    private String content;
    private String type; // 文本/代码
    private String deadline;
    private String requirements;
    private Integer status; // 0:未发布, 1:已发布, 2:已截止, 3:已结束
    private Integer maxScore;
    private Integer submitCount;
    private LocalDateTime createTime;
    private LocalDateTime updateTime;
    private Integer isDeleted = 0;
}