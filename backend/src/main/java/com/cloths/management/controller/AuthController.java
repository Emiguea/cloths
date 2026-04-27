package com.cloths.management.controller;

import cn.hutool.core.util.StrUtil;
import com.cloths.management.annotation.OperationLog;
import com.cloths.management.common.Result;
import com.cloths.management.entity.User;
import com.cloths.management.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/auth")
public class AuthController {
    
    @Autowired
    private UserService userService;
    
    @PostMapping("/login")
    @OperationLog(module = "系统登录", operationType = "LOGIN", businessType = "User")
    public Result<Map<String, Object>> login(@RequestBody Map<String, String> loginForm) {
        String username = loginForm.get("username");
        String password = loginForm.get("password");
        
        if (StrUtil.isBlank(username) || StrUtil.isBlank(password)) {
            return Result.error("用户名或密码不能为空");
        }
        
        User user = userService.getByUsername(username);
        if (user == null) {
            return Result.error("用户不存在");
        }
        
        if (user.getStatus() == 0) {
            return Result.error("用户已被禁用");
        }
        
        boolean valid = userService.validatePassword(password, user.getPassword());
        if (!valid) {
            return Result.error("密码错误");
        }
        
        List<String> permissions = userService.getUserPermissions(user.getId());
        List<String> roles = userService.getUserRoles(user.getId());
        
        Map<String, Object> result = new HashMap<>();
        result.put("userId", user.getId());
        result.put("username", user.getUsername());
        result.put("realName", user.getRealName());
        result.put("roles", roles);
        result.put("permissions", permissions);
        
        return Result.success("登录成功", result);
    }
    
    @GetMapping("/info")
    public Result<User> getUserInfo(@RequestHeader(value = "X-User-Id", required = false) Long userId) {
        if (userId == null) {
            return Result.error("未登录");
        }
        User user = userService.getById(userId);
        if (user != null) {
            user.setPassword(null);
        }
        return Result.success(user);
    }
    
    @GetMapping("/permissions")
    public Result<List<String>> getPermissions(@RequestHeader(value = "X-User-Id", required = false) Long userId) {
        if (userId == null) {
            return Result.error("未登录");
        }
        List<String> permissions = userService.getUserPermissions(userId);
        return Result.success(permissions);
    }
}
