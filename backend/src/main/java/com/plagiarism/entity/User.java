package com.plagiarism.entity;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@TableName("user")
public class User {
    private Long id;
    private String username;
    private String password;
    private String realName;
    private String studentId;
    private String department;
    private Integer role; // 0:学生, 1:教师
    private String email;
    private String phone;
    private String avatar;
    private Integer status; // 0:正常, 1:禁用
    private LocalDateTime createTime;
    private LocalDateTime updateTime;
    private Integer isDeleted = 0;

    // 非数据库字段，仅用于返回给前端的token
    @TableField(exist = false)
    private String token;
}