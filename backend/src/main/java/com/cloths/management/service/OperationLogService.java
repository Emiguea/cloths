package com.cloths.management.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import com.cloths.management.entity.OperationLog;

public interface OperationLogService extends IService<OperationLog> {
    Page<OperationLog> pageLogs(Integer pageNum, Integer pageSize, String username, String operationType, String moduleName);
    void saveLog(OperationLog log);
}
