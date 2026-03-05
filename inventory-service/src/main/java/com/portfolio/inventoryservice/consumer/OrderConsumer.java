package com.portfolio.inventoryservice.consumer;

import com.portfolio.inventoryservice.event.OrderCreatedEvent;
import com.portfolio.inventoryservice.service.InventoryService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Component;

@Slf4j
@Component
@RequiredArgsConstructor
public class OrderConsumer {

    private final InventoryService inventoryService;

    @RabbitListener(queues = "${rabbitmq.order.queue}")
    public void consumeOrderCreatedEvent(OrderCreatedEvent event) {
        log.info("Received OrderCreatedEvent for orderId={}", event.getOrderId());
        inventoryService.processOrder(event);
    }
}
