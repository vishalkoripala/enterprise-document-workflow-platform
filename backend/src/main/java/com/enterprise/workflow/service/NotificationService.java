package com.enterprise.workflow.service;

import com.enterprise.workflow.model.Notification;
import com.enterprise.workflow.model.User;
import java.util.List;

public interface NotificationService {
    void sendNotification(User user, String title, String message);
    List<Notification> getNotificationsForUser(User user);
    long countUnreadNotifications(User user);
    void markAsRead(Long notificationId, User user);
    void markAllAsRead(User user);
}
