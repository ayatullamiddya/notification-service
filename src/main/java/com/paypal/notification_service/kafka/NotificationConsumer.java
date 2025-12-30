package com.paypal.notification_service.kafka;


import com.fasterxml.jackson.core.JsonProcessingException;

import com.paypal.commonlib.dto.TransactionEvent;
import com.paypal.notification_service.entity.Notification;
import com.paypal.notification_service.entity.Transaction;
import com.paypal.notification_service.service.INotificationService;
import lombok.AllArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;
import tools.jackson.databind.ObjectMapper;

import java.time.LocalDateTime;

@Component
@AllArgsConstructor
public class NotificationConsumer {
    private final static Logger log = LoggerFactory.getLogger(NotificationConsumer.class);
    private final INotificationService notificationService;
    private final ObjectMapper objectMapper;


    @KafkaListener(topics = "transaction-topic", groupId = "notification-group")
    public void listener(TransactionEvent transaction)throws JsonProcessingException {
        log.debug("notificaion msg: "+transaction);
       // TransactionEvent transaction = objectMapper.readValue(message);
        Notification notification = new Notification();
        Long recieverUserId = transaction.getReceiverId();
        Long senderUserId = transaction.getSenderId();
        String notify = "$ "+transaction.getAmount()+" received from "+transaction.getSenderId();
        notification.setUserId(String.valueOf(recieverUserId));
        notification.setMessage(notify);
        notification.setSentAt(LocalDateTime.now());
        notificationService.saveNotification(notification);
        log.info("sent notification");

    }

    @KafkaListener(topics = "transaction-topic.DLT",groupId = "notification-dlt-group")
    public void deadLetterTopic(TransactionEvent transactionEvent) throws JsonProcessingException {
        log.debug("notificaion moved to dlt msg: "+transactionEvent);
        // TransactionEvent transaction = objectMapper.readValue(message);
        Notification notification = new Notification();
        Long recieverUserId = transactionEvent.getReceiverId();
        Long senderUserId = transactionEvent.getSenderId();
        String notify = "$ "+transactionEvent.getAmount()+" received from "+transactionEvent.getSenderId();
        notification.setUserId(String.valueOf(recieverUserId));
        notification.setMessage(notify);
        notification.setSentAt(LocalDateTime.now());
        notificationService.saveNotification(notification);
        log.info("sent notification");
    }

}
