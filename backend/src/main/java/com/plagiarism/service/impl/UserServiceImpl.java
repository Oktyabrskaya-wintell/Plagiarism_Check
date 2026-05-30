package com.plagiarism.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.plagiarism.dao.UserMapper;
import com.plagiarism.entity.User;
import com.plagiarism.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class UserServiceImpl extends ServiceImpl<UserMapper, User> implements UserService {
    @Autowired
    private PasswordEncoder passwordEncoder;

    @Override
    public User findByUsername(String username) {
        QueryWrapper<User> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("username", username);
        return getOne(queryWrapper);
    }

    @Override
    public User findById(Long id) {
        return getById(id);
    }

    @Override
    public boolean save(User user) {
        // 加密密码
        user.setPassword(passwordEncoder.encode(user.getPassword()));
        user.setCreateTime(java.time.LocalDateTime.now());
        user.setUpdateTime(java.time.LocalDateTime.now());
        user.setStatus(0); // 默认正常状态
        return super.save(user);
    }

    @Override
    public int update(User user) {
        user.setUpdateTime(java.time.LocalDateTime.now());
        return updateById(user) ? 1 : 0;
    }

    @Override
    public List<User> findAll() {
        return list();
    }

    @Override
    public User changePassword(Long userId, String oldPassword, String newPassword) {
        User user = getById(userId);
        if (user == null) {
            return null;
        }

        // 验证旧密码
        if (!passwordEncoder.matches(oldPassword, user.getPassword())) {
            return null;
        }

        // 更新密码
        user.setPassword(passwordEncoder.encode(newPassword));
        updateById(user);
        return user;
    }

    @Override
    public List<User> findByRole(Integer role) {
        QueryWrapper<User> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("role", role);
        return list(queryWrapper);
    }

    @Override
    public int delete(Long id) {
        return removeById(id) ? 1 : 0;
    }

    @Override
    public int batchImport(List<User> users) {
        int successCount = 0;
        for (User user : users) {
            try {
                user.setPassword(passwordEncoder.encode(user.getPassword()));
                user.setCreateTime(java.time.LocalDateTime.now());
                user.setUpdateTime(java.time.LocalDateTime.now());
                user.setStatus(0);
                super.save(user);
                successCount++;
            } catch (Exception e) {
                // 记录导入失败的日志
            }
        }
        return successCount;
    }
}