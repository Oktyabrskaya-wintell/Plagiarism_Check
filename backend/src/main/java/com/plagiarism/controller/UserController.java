package com.plagiarism.controller;

import com.plagiarism.common.ApiResult;
import com.plagiarism.entity.User;
import com.plagiarism.entity.UserDetails;
import com.plagiarism.service.UserService;
import com.plagiarism.utils.JwtUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/user")
public class UserController {
    @Autowired
    private UserService userService;
    @Autowired
    private JwtUtils jwtUtils;
    @Autowired
    private PasswordEncoder passwordEncoder;

    @PostMapping("/register")
    public ApiResult<User> register(@RequestBody User user) {
        try {
            user.setCreateTime(java.time.LocalDateTime.now());
            user.setUpdateTime(java.time.LocalDateTime.now());
            userService.save(user);
            return ApiResult.success(user, "注册成功");
        } catch (Exception e) {
            return ApiResult.error("注册失败: " + e.getMessage());
        }
    }

    @PostMapping("/login")
    public ApiResult<User> login(@RequestBody User user) {
        try {
            User foundUser = userService.findByUsername(user.getUsername());
            if (foundUser != null && passwordEncoder.matches(user.getPassword(), foundUser.getPassword())) {
                // 生成JWT token
                UserDetails userDetails = new UserDetails();
                userDetails.setId(foundUser.getId());
                userDetails.setUsername(foundUser.getUsername());
                userDetails.setRole(foundUser.getRole());
                userDetails.setRealName(foundUser.getRealName());
                String token = jwtUtils.generateToken(userDetails);
                foundUser.setToken(token);
                return ApiResult.success(foundUser, "登录成功");
            }
            return ApiResult.error("用户名或密码错误");
        } catch (Exception e) {
            return ApiResult.error("登录失败: " + e.getMessage());
        }
    }

    @PostMapping
    public ApiResult<User> saveOrUpdateUser(@RequestBody User user) {
        try {
            if (user.getId() != null) {
                // 更新用户
                userService.update(user);
                return ApiResult.success(user, "更新成功");
            } else {
                // 新增用户
                user.setCreateTime(java.time.LocalDateTime.now());
                user.setUpdateTime(java.time.LocalDateTime.now());
                userService.save(user);
                return ApiResult.success(user, "添加成功");
            }
        } catch (Exception e) {
            return ApiResult.error("操作失败: " + e.getMessage());
        }
    }

    @DeleteMapping("/{id}")
    public ApiResult<Void> deleteUser(@PathVariable Long id) {
        try {
            User user = userService.findById(id);
            if (user == null) {
                return ApiResult.notFound();
            }
            userService.delete(id);
            return ApiResult.success(null, "删除成功");
        } catch (Exception e) {
            return ApiResult.error("删除失败: " + e.getMessage());
        }
    }

    @GetMapping("/{id}")
    public ApiResult<User> getUser(@PathVariable Long id) {
        try {
            User user = userService.findById(id);
            if (user == null) {
                return ApiResult.notFound();
            }
            return ApiResult.success(user);
        } catch (Exception e) {
            return ApiResult.error("获取用户信息失败: " + e.getMessage());
        }
    }

    @GetMapping("/all")
    public ApiResult<List<User>> getAllUsers() {
        try {
            return ApiResult.success(userService.findAll());
        } catch (Exception e) {
            return ApiResult.error("获取用户列表失败: " + e.getMessage());
        }
    }

    @PutMapping("/password")
    public ApiResult<User> changePassword(@RequestBody PasswordChangeRequest request) {
        try {
            User user = userService.changePassword(request.getUserId(), request.getOldPassword(), request.getNewPassword());
            if (user == null) {
                return ApiResult.error("密码错误或用户不存在");
            }
            return ApiResult.success(user, "密码修改成功");
        } catch (Exception e) {
            return ApiResult.error("密码修改失败: " + e.getMessage());
        }
    }

    @GetMapping("/role/{role}")
    public ApiResult<List<User>> getUsersByRole(@PathVariable Integer role) {
        try {
            return ApiResult.success(userService.findByRole(role));
        } catch (Exception e) {
            return ApiResult.error("获取用户列表失败: " + e.getMessage());
        }
    }

    @PostMapping("/batch-import")
    public ApiResult<BatchImportResult> batchImport(@RequestBody List<User> users) {
        try {
            int successCount = userService.batchImport(users);
            BatchImportResult result = new BatchImportResult();
            result.setTotal(users.size());
            result.setSuccess(successCount);
            result.setFailed(users.size() - successCount);
            return ApiResult.success(result, "批量导入完成");
        } catch (Exception e) {
            return ApiResult.error("批量导入失败: " + e.getMessage());
        }
    }
}

class PasswordChangeRequest {
    private Long userId;
    private String oldPassword;
    private String newPassword;

    public Long getUserId() { return userId; }
    public void setUserId(Long userId) { this.userId = userId; }
    public String getOldPassword() { return oldPassword; }
    public void setOldPassword(String oldPassword) { this.oldPassword = oldPassword; }
    public String getNewPassword() { return newPassword; }
    public void setNewPassword(String newPassword) { this.newPassword = newPassword; }
}

class BatchImportResult {
    private int total;
    private int success;
    private int failed;

    public int getTotal() { return total; }
    public void setTotal(int total) { this.total = total; }
    public int getSuccess() { return success; }
    public void setSuccess(int success) { this.success = success; }
    public int getFailed() { return failed; }
    public void setFailed(int failed) { this.failed = failed; }
}