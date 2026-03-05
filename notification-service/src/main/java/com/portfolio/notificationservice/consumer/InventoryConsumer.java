package com.portfolio.notificationservice.consumer;

import com.portfolio.notificationservice.event.InventoryUpdatedEvent;
import com.portfolio.notificationservice.service.NotificationService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Component;

@Slf4j
@Component
@RequiredArgsConstructor
public class InventoryConsumer {

    private final NotificationService notificationService;

    @RabbitListener(queues = "${rabbitmq.inventory.queue}")
    public void consumeInventoryUpdatedEvent(InventoryUpdatedEvent event) {
        log.info("Received InventoryUpdatedEvent for orderId={}, status={}",
                event.getOrderId(), event.getStatus());
        notificationService.sendNotification(event);
    }
}
