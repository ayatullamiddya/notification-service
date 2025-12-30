package com.paypal.notification_service.controller;


import com.paypal.notification_service.entity.Notification;
import com.paypal.notification_service.service.INotificationService;
import lombok.AllArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("paypal/api/notification/v1")
@AllArgsConstructor
public class NotificationController {
    private final INotificationService notificationService;

    @PostMapping("/notify")
    public ResponseEntity<?> sendNotification(@RequestBody Notification notification){
        Notification notification1 = notificationService.saveNotification(notification);
        return ResponseEntity.ok(notification1);
    }

    @GetMapping("/{userId}")
    public ResponseEntity<?> getNotificationsByUser(@PathVariable String userId){
        List<Notification> notificationByUserId = notificationService.getNotificationByUserId(userId);
        return ResponseEntity.ok(notificationByUserId);
    }

}
