package com.paypal.notification_service.service;

import com.paypal.notification_service.entity.Notification;

import java.util.List;

public interface INotificationService {
    Notification saveNotification(Notification notification);
    List<Notification> getNotificationByUserId(String userId);
}
