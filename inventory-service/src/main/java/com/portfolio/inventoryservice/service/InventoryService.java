package com.portfolio.inventoryservice.service;

import com.portfolio.inventoryservice.event.InventoryUpdatedEvent;
import com.portfolio.inventoryservice.event.OrderCreatedEvent;
import com.portfolio.inventoryservice.model.Product;
import com.portfolio.inventoryservice.repository.ProductRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
public class InventoryService {

    private final ProductRepository productRepository;
    private final RabbitTemplate rabbitTemplate;

    @Value("${rabbitmq.exchange}")
    private String exchange;

    @Value("${rabbitmq.inventory.routing-key}")
    private String inventoryRoutingKey;

    @Transactional
    public void processOrder(OrderCreatedEvent event) {
        log.info("Processing inventory for orderId={}", event.getOrderId());

        for (OrderCreatedEvent.OrderItemEvent item : event.getItems()) {
            Product product = productRepository.findById(item.getProductId())
                    .orElseThrow(() -> new RuntimeException("Product not found: " + item.getProductId()));

            if (product.getStockQuantity() < item.getQuantity()) {
                log.warn("Insufficient stock for productId={}. Available={}, requested={}",
                        item.getProductId(), product.getStockQuantity(), item.getQuantity());
                publishInventoryEvent(event, "INSUFFICIENT_STOCK",
                        "Not enough stock for product: " + item.getProductId());
                return;
            }

            product.setStockQuantity(product.getStockQuantity() - item.getQuantity());
            productRepository.save(product);
            log.info("Updated stock for productId={}. New quantity={}",
                    product.getId(), product.getStockQuantity());
        }

        publishInventoryEvent(event, "CONFIRMED", "All items reserved successfully");
    }

    public List<Product> findAll() {
        return productRepository.findAll();
    }

    public Product findById(String id) {
        return productRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Product not found: " + id));
    }

    private void publishInventoryEvent(OrderCreatedEvent order, String status, String message) {
        InventoryUpdatedEvent event = InventoryUpdatedEvent.builder()
                .orderId(order.getOrderId())
                .customerId(order.getCustomerId())
                .status(status)
                .message(message)
                .timestamp(LocalDateTime.now())
                .build();

        rabbitTemplate.convertAndSend(exchange, inventoryRoutingKey, event);
        log.info("Published InventoryUpdatedEvent for orderId={} with status={}", order.getOrderId(), status);
    }
}
