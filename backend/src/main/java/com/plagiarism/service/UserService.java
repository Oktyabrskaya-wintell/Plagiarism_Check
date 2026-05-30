package com.plagiarism.service;

import com.plagiarism.entity.User;

import java.util.List;

public interface UserService {
    User findByUsername(String username);
    User findById(Long id);
    boolean save(User user);
    int update(User user);
    List<User> findAll();
    User changePassword(Long userId, String oldPassword, String newPassword);
    List<User> findByRole(Integer role);
    int batchImport(List<User> users);
    int delete(Long id);
}