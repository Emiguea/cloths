package com.cloths.management.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.cloths.management.entity.Notification;
import com.cloths.management.entity.User;
import com.cloths.management.mapper.NotificationMapper;
import com.cloths.management.service.NotificationService;
import com.cloths.management.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class NotificationServiceImpl extends ServiceImpl<NotificationMapper, Notification> implements NotificationService {
    
    @Autowired
    private UserService userService;
    
    @Override
    public Page<Notification> pageByUser(Long userId, Integer pageNum, Integer pageSize, Integer isRead) {
        LambdaQueryWrapper<Notification> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(userId != null, Notification::getUserId, userId);
        if (isRead != null) {
            wrapper.eq(Notification::getIsRead, isRead);
        }
        wrapper.orderByDesc(Notification::getCreateTime);
        
        Page<Notification> page = new Page<>(pageNum, pageSize);
        return this.page(page, wrapper);
    }
    
    @Override
    public List<Notification> getUnreadByUser(Long userId) {
        LambdaQueryWrapper<Notification> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Notification::getUserId, userId).or().isNull(Notification::getUserId);
        wrapper.eq(Notification::getIsRead, 0);
        wrapper.orderByDesc(Notification::getCreateTime);
        return this.list(wrapper);
    }
    
    @Override
    public long countUnreadByUser(Long userId) {
        LambdaQueryWrapper<Notification> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Notification::getUserId, userId).or().isNull(Notification::getUserId);
        wrapper.eq(Notification::getIsRead, 0);
        return this.count(wrapper);
    }
    
    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean markAsRead(Long notificationId, Long userId) {
        Notification notification = this.getById(notificationId);
        if (notification == null) {
            return false;
        }
        if (notification.getUserId() != null && !notification.getUserId().equals(userId)) {
            return false;
        }
        notification.setIsRead(1);
        notification.setReadTime(LocalDateTime.now());
        return this.updateById(notification);
    }
    
    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean markAllAsRead(Long userId) {
        LambdaQueryWrapper<Notification> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Notification::getUserId, userId).or().isNull(Notification::getUserId);
        wrapper.eq(Notification::getIsRead, 0);
        
        List<Notification> notifications = this.list(wrapper);
        for (Notification notification : notifications) {
            notification.setIsRead(1);
            notification.setReadTime(LocalDateTime.now());
        }
        
        return this.updateBatchById(notifications);
    }
    
    @Override
    @Transactional(rollbackFor = Exception.class)
    public void createNotification(Long userId, String type, String title, String content, String relatedType, Long relatedId) {
        if (userId == null) {
            List<User> users = userService.list();
            for (User user : users) {
                Notification notification = new Notification();
                notification.setUserId(user.getId());
                notification.setNotificationType(type);
                notification.setTitle(title);
                notification.setContent(content);
                notification.setRelatedType(relatedType);
                notification.setRelatedId(relatedId);
                notification.setIsRead(0);
                this.save(notification);
            }
        } else {
            Notification notification = new Notification();
            notification.setUserId(userId);
            notification.setNotificationType(type);
            notification.setTitle(title);
            notification.setContent(content);
            notification.setRelatedType(relatedType);
            notification.setRelatedId(relatedId);
            notification.setIsRead(0);
            this.save(notification);
        }
    }
}
