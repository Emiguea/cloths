package com.cloths.management.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.cloths.management.entity.User;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Select;

import java.util.List;

@Mapper
public interface UserMapper extends BaseMapper<User> {
    
    @Select("SELECT p.permission_code FROM users u " +
            "LEFT JOIN user_roles ur ON u.id = ur.user_id " +
            "LEFT JOIN role_permissions rp ON ur.role_id = rp.role_id " +
            "LEFT JOIN permissions p ON rp.permission_id = p.id " +
            "WHERE u.id = #{userId} AND u.deleted = 0 AND p.deleted = 0 " +
            "GROUP BY p.permission_code")
    List<String> selectPermissionCodesByUserId(Long userId);
    
    @Select("SELECT r.role_code FROM users u " +
            "LEFT JOIN user_roles ur ON u.id = ur.user_id " +
            "LEFT JOIN roles r ON ur.role_id = r.id " +
            "WHERE u.id = #{userId} AND u.deleted = 0 AND r.deleted = 0 " +
            "GROUP BY r.role_code")
    List<String> selectRoleCodesByUserId(Long userId);
}
