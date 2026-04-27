package com.cloths.management.aspect;

import cn.hutool.json.JSONUtil;
import com.cloths.management.annotation.OperationLog;
import com.cloths.management.common.UserContext;
import com.cloths.management.entity.OperationLog;
import com.cloths.management.service.OperationLogService;
import org.aspectj.lang.JoinPoint;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.*;
import org.aspectj.lang.reflect.MethodSignature;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

import javax.servlet.http.HttpServletRequest;
import java.lang.reflect.Method;
import java.time.LocalDateTime;

@Aspect
@Component
public class OperationLogAspect {
    
    @Autowired
    private OperationLogService operationLogService;
    
    private static final ThreadLocal<OperationLog> LOG_THREAD_LOCAL = new ThreadLocal<>();
    private static final ThreadLocal<Long> START_TIME_THREAD_LOCAL = new ThreadLocal<>();
    
    @Pointcut("@annotation(com.cloths.management.annotation.OperationLog)")
    public void logPointcut() {
    }
    
    @Before("logPointcut()")
    public void doBefore(JoinPoint joinPoint) {
        START_TIME_THREAD_LOCAL.set(System.currentTimeMillis());
        
        OperationLog log = new OperationLog();
        
        MethodSignature signature = (MethodSignature) joinPoint.getSignature();
        Method method = signature.getMethod();
        OperationLog annotation = method.getAnnotation(OperationLog.class);
        
        if (annotation != null) {
            log.setModuleName(annotation.module());
            log.setBusinessType(annotation.businessType());
            log.setOperationType(annotation.operationType());
        }
        
        Long userId = UserContext.getUserId();
        String username = UserContext.getUsername();
        if (userId != null) {
            log.setUserId(userId);
        }
        if (username != null) {
            log.setUsername(username);
        }
        
        ServletRequestAttributes attributes = (ServletRequestAttributes) RequestContextHolder.getRequestAttributes();
        if (attributes != null) {
            HttpServletRequest request = attributes.getRequest();
            log.setRequestMethod(request.getMethod());
            log.setRequestUrl(request.getRequestURI());
            log.setIpAddress(getIpAddress(request));
            log.setUserAgent(request.getHeader("User-Agent"));
            
            try {
                Object[] args = joinPoint.getArgs();
                if (args != null && args.length > 0) {
                    log.setRequestParams(JSONUtil.toJsonStr(args));
                }
            } catch (Exception e) {
            }
        }
        
        log.setOperationTime(LocalDateTime.now());
        LOG_THREAD_LOCAL.set(log);
    }
    
    @Around("logPointcut()")
    public Object doAround(ProceedingJoinPoint joinPoint) throws Throwable {
        Object result = null;
        try {
            result = joinPoint.proceed();
            return result;
        } finally {
            Long startTime = START_TIME_THREAD_LOCAL.get();
            if (startTime != null) {
                long executionTime = System.currentTimeMillis() - startTime;
                OperationLog log = LOG_THREAD_LOCAL.get();
                if (log != null) {
                    log.setExecutionTime(executionTime);
                }
            }
        }
    }
    
    @AfterReturning(pointcut = "logPointcut()", returning = "result")
    public void doAfterReturning(JoinPoint joinPoint, Object result) {
        try {
            OperationLog log = LOG_THREAD_LOCAL.get();
            if (log == null) {
                return;
            }
            
            String businessName = UserContext.getBusinessName();
            if (businessName != null && !businessName.isEmpty()) {
                log.setBusinessName(businessName);
            }
            
            if (result != null) {
                try {
                    String resultJson = JSONUtil.toJsonStr(result);
                    log.setResponseMsg(resultJson);
                    log.setResponseCode(200);
                } catch (Exception e) {
                    log.setResponseMsg(result.toString());
                    log.setResponseCode(200);
                }
            }
            
            saveLog(log);
        } finally {
            clearThreadLocal();
        }
    }
    
    @AfterThrowing(pointcut = "logPointcut()", throwing = "e")
    public void doAfterThrowing(JoinPoint joinPoint, Exception e) {
        try {
            OperationLog log = LOG_THREAD_LOCAL.get();
            if (log == null) {
                return;
            }
            
            String businessName = UserContext.getBusinessName();
            if (businessName != null && !businessName.isEmpty()) {
                log.setBusinessName(businessName);
            }
            
            log.setResponseCode(500);
            log.setResponseMsg(e.getMessage());
            
            saveLog(log);
        } finally {
            clearThreadLocal();
        }
    }
    
    private void saveLog(OperationLog log) {
        try {
            operationLogService.saveLog(log);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
    
    private void clearThreadLocal() {
        LOG_THREAD_LOCAL.remove();
        START_TIME_THREAD_LOCAL.remove();
        UserContext.setBusinessName(null);
    }
    
    private String getIpAddress(HttpServletRequest request) {
        String ip = request.getHeader("X-Forwarded-For");
        if (ip == null || ip.length() == 0 || "unknown".equalsIgnoreCase(ip)) {
            ip = request.getHeader("Proxy-Client-IP");
        }
        if (ip == null || ip.length() == 0 || "unknown".equalsIgnoreCase(ip)) {
            ip = request.getHeader("WL-Proxy-Client-IP");
        }
        if (ip == null || ip.length() == 0 || "unknown".equalsIgnoreCase(ip)) {
            ip = request.getHeader("HTTP_CLIENT_IP");
        }
        if (ip == null || ip.length() == 0 || "unknown".equalsIgnoreCase(ip)) {
            ip = request.getHeader("HTTP_X_FORWARDED_FOR");
        }
        if (ip == null || ip.length() == 0 || "unknown".equalsIgnoreCase(ip)) {
            ip = request.getRemoteAddr();
        }
        if (ip != null && ip.contains(",")) {
            ip = ip.split(",")[0].trim();
        }
        return ip;
    }
}
