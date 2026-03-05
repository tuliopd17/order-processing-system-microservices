package com.portfolio.notificationservice.event;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class InventoryUpdatedEvent {

    private Long orderId;
    private String customerId;
    private String status;
    private String message;
    private LocalDateTime timestamp;
}
