package com.cloths.management.interceptor;

import cn.hutool.core.util.StrUtil;
import com.cloths.management.common.UserContext;
import com.cloths.management.entity.User;
import com.cloths.management.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.web.method.HandlerMethod;
import org.springframework.web.servlet.HandlerInterceptor;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.util.List;

@Component
public class AuthInterceptor implements HandlerInterceptor {
    
    @Autowired
    private UserService userService;
    
    private static final String USER_ID_HEADER = "X-User-Id";
    private static final String USERNAME_HEADER = "X-Username";
    
    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) throws Exception {
        if ("OPTIONS".equals(request.getMethod())) {
            return true;
        }
        
        String userIdStr = request.getHeader(USER_ID_HEADER);
        String username = request.getHeader(USERNAME_HEADER);
        
        if (StrUtil.isBlank(userIdStr)) {
            userIdStr = request.getHeader("userId");
        }
        if (StrUtil.isBlank(username)) {
            username = request.getHeader("username");
        }
        
        if (StrUtil.isNotBlank(userIdStr)) {
            try {
                Long userId = Long.parseLong(userIdStr);
                UserContext.setUserId(userId);
                
                if (StrUtil.isNotBlank(username)) {
                    UserContext.setUsername(username);
                }
                
                List<String> permissions = userService.getUserPermissions(userId);
                UserContext.setPermissions(permissions);
                
                List<String> roles = userService.getUserRoles(userId);
                UserContext.setRoles(roles);
                
            } catch (NumberFormatException e) {
            }
        }
        
        return true;
    }
    
    @Override
    public void afterCompletion(HttpServletRequest request, HttpServletResponse response, Object handler, Exception ex) throws Exception {
        UserContext.clear();
    }
}
