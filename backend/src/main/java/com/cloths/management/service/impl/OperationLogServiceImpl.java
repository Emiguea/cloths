package com.cloths.management.service.impl;

import cn.hutool.core.util.StrUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.cloths.management.entity.OperationLog;
import com.cloths.management.mapper.OperationLogMapper;
import com.cloths.management.service.OperationLogService;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;

@Service
public class OperationLogServiceImpl extends ServiceImpl<OperationLogMapper, OperationLog> implements OperationLogService {
    
    @Override
    public Page<OperationLog> pageLogs(Integer pageNum, Integer pageSize, String username, String operationType, String moduleName) {
        LambdaQueryWrapper<OperationLog> wrapper = new LambdaQueryWrapper<>();
        if (StrUtil.isNotBlank(username)) {
            wrapper.like(OperationLog::getUsername, username);
        }
        if (StrUtil.isNotBlank(operationType)) {
            wrapper.eq(OperationLog::getOperationType, operationType);
        }
        if (StrUtil.isNotBlank(moduleName)) {
            wrapper.eq(OperationLog::getModuleName, moduleName);
        }
        wrapper.orderByDesc(OperationLog::getOperationTime);
        
        Page<OperationLog> page = new Page<>(pageNum, pageSize);
        return this.page(page, wrapper);
    }
    
    @Override
    public void saveLog(OperationLog log) {
        if (log.getOperationTime() == null) {
            log.setOperationTime(LocalDateTime.now());
        }
        this.save(log);
    }
}
