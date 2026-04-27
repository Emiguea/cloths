package com.cloths.management.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import com.cloths.management.entity.Notification;

import java.util.List;

public interface NotificationService extends IService<Notification> {
    
    Page<Notification> pageByUser(Long userId, Integer pageNum, Integer pageSize, Integer isRead);
    
    List<Notification> getUnreadByUser(Long userId);
    
    long countUnreadByUser(Long userId);
    
    boolean markAsRead(Long notificationId, Long userId);
    
    boolean markAllAsRead(Long userId);
    
    void createNotification(Long userId, String type, String title, String content, String relatedType, Long relatedId);
}
