package com.quick_pay.notification_service.service;

import com.quick_pay.notification_service.entity.Notification;

import java.util.List;

public interface NotificationService {

    Notification sendNotification(Notification notification);

    List<Notification> getNotificationsByUserId(String userId);
}
