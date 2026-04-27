package com.cloths.management.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.cloths.management.entity.User;

import java.util.List;

public interface UserService extends IService<User> {
    User getByUsername(String username);
    List<String> getUserPermissions(Long userId);
    List<String> getUserRoles(Long userId);
    boolean validatePassword(String rawPassword, String encodedPassword);
    String encodePassword(String rawPassword);
}
