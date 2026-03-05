package com.portfolio.notificationservice.service;

import com.portfolio.notificationservice.event.InventoryUpdatedEvent;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

@Slf4j
@Service
public class NotificationService {

    public void sendNotification(InventoryUpdatedEvent event) {
        String subject = buildSubject(event);
        String body = buildBody(event);

        // Simulating email dispatch — in production, integrate with
        // SendGrid, AWS SES, JavaMailSender, etc.
        log.info("==============================================");
        log.info("  [EMAIL NOTIFICATION]");
        log.info("  To     : customer-{}@example.com", event.getCustomerId());
        log.info("  Subject: {}", subject);
        log.info("  Body   : {}", body);
        log.info("==============================================");
    }

    private String buildSubject(InventoryUpdatedEvent event) {
        return "CONFIRMED".equals(event.getStatus())
                ? "Your order #" + event.getOrderId() + " has been confirmed!"
                : "Update on your order #" + event.getOrderId();
    }

    private String buildBody(InventoryUpdatedEvent event) {
        return String.format(
                "Hello %s, your order #%d status is [%s]. %s",
                event.getCustomerId(),
                event.getOrderId(),
                event.getStatus(),
                event.getMessage()
        );
    }
}
