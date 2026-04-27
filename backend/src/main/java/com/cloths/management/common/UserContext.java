package com.cloths.management.common;

import java.util.List;

public class UserContext {
    private static final ThreadLocal<Long> USER_ID_HOLDER = new ThreadLocal<>();
    private static final ThreadLocal<String> USERNAME_HOLDER = new ThreadLocal<>();
    private static final ThreadLocal<List<String>> PERMISSIONS_HOLDER = new ThreadLocal<>();
    private static final ThreadLocal<List<String>> ROLES_HOLDER = new ThreadLocal<>();
    private static final ThreadLocal<String> BUSINESS_NAME_HOLDER = new ThreadLocal<>();
    
    public static void setUserId(Long userId) {
        USER_ID_HOLDER.set(userId);
    }
    
    public static Long getUserId() {
        return USER_ID_HOLDER.get();
    }
    
    public static void setUsername(String username) {
        USERNAME_HOLDER.set(username);
    }
    
    public static String getUsername() {
        return USERNAME_HOLDER.get();
    }
    
    public static void setPermissions(List<String> permissions) {
        PERMISSIONS_HOLDER.set(permissions);
    }
    
    public static List<String> getPermissions() {
        return PERMISSIONS_HOLDER.get();
    }
    
    public static void setRoles(List<String> roles) {
        ROLES_HOLDER.set(roles);
    }
    
    public static List<String> getRoles() {
        return ROLES_HOLDER.get();
    }
    
    public static void setBusinessName(String businessName) {
        BUSINESS_NAME_HOLDER.set(businessName);
    }
    
    public static String getBusinessName() {
        return BUSINESS_NAME_HOLDER.get();
    }
    
    public static boolean hasPermission(String permission) {
        List<String> permissions = getPermissions();
        if (permissions == null || permissions.isEmpty()) {
            return false;
        }
        return permissions.contains(permission);
    }
    
    public static boolean hasAnyPermission(String... permissions) {
        for (String permission : permissions) {
            if (hasPermission(permission)) {
                return true;
            }
        }
        return false;
    }
    
    public static void clear() {
        USER_ID_HOLDER.remove();
        USERNAME_HOLDER.remove();
        PERMISSIONS_HOLDER.remove();
        ROLES_HOLDER.remove();
        BUSINESS_NAME_HOLDER.remove();
    }
}
