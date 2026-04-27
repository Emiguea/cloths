package com.cloths.management.interceptor;

import com.cloths.management.annotation.RequiresPermission;
import com.cloths.management.common.UserContext;
import com.cloths.management.exception.PermissionException;
import org.springframework.stereotype.Component;
import org.springframework.web.method.HandlerMethod;
import org.springframework.web.servlet.HandlerInterceptor;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.lang.reflect.Method;

@Component
public class PermissionInterceptor implements HandlerInterceptor {
    
    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) throws Exception {
        if (!(handler instanceof HandlerMethod)) {
            return true;
        }
        
        HandlerMethod handlerMethod = (HandlerMethod) handler;
        Method method = handlerMethod.getMethod();
        Class<?> clazz = method.getDeclaringClass();
        
        RequiresPermission classAnnotation = clazz.getAnnotation(RequiresPermission.class);
        RequiresPermission methodAnnotation = method.getAnnotation(RequiresPermission.class);
        
        if (methodAnnotation != null) {
            checkPermission(methodAnnotation);
        } else if (classAnnotation != null) {
            checkPermission(classAnnotation);
        }
        
        return true;
    }
    
    private void checkPermission(RequiresPermission annotation) {
        String value = annotation.value();
        String[] permissions = annotation.permissions();
        RequiresPermission.Logical logical = annotation.logical();
        
        String[] requiredPermissions;
        if (permissions.length > 0) {
            requiredPermissions = permissions;
        } else if (!value.isEmpty()) {
            requiredPermissions = new String[]{value};
        } else {
            return;
        }
        
        boolean hasPermission;
        if (logical == RequiresPermission.Logical.AND) {
            hasPermission = true;
            for (String perm : requiredPermissions) {
                if (!UserContext.hasPermission(perm)) {
                    hasPermission = false;
                    break;
                }
            }
        } else {
            hasPermission = UserContext.hasAnyPermission(requiredPermissions);
        }
        
        if (!hasPermission) {
            throw new PermissionException("没有权限执行此操作，请联系管理员");
        }
    }
}
