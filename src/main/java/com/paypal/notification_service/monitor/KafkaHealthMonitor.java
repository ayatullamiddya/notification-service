package com.paypal.notification_service.monitor;

import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.net.InetSocketAddress;
import java.net.Socket;
import java.util.concurrent.atomic.AtomicInteger;

@Component
@Slf4j
public class KafkaHealthMonitor {

    private static final int MAX_FAILURES = 2;
    private static final int KAFKA_PORT = 9092;
    private static final String KAFKA_HOST = "localhost";

    private final AtomicInteger failureCount = new AtomicInteger(0);
    private volatile boolean alertSent = false;

    @Scheduled(fixedDelay = 5000) // every 5 seconds
    public void monitorKafka() {
        if (isKafkaUp()) {
            if (failureCount.get() > 0) {
                log.info("Kafka is back UP. Resetting failure counter.");
            }
            failureCount.set(0);
            alertSent = false;
        } else {
            int count = failureCount.incrementAndGet();
            log.warn("Kafka DOWN. Retry attempt {}", count);

            if (count >= MAX_FAILURES && !alertSent) {
                alertSent = true;
                sendAlertMail(count);
            }
        }
    }

    private boolean isKafkaUp() {
        try (Socket socket = new Socket()) {
            socket.connect(new InetSocketAddress(KAFKA_HOST, KAFKA_PORT), 2000);
            return true;
        } catch (Exception e) {
            return false;
        }
    }

    private void sendAlertMail(int count) {
        log.error("Kafka DOWN for {} attempts. Sending alert mail!", count);
        // call mail service here
    }
}

