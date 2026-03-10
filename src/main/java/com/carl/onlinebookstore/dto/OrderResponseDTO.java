package com.carl.onlinebookstore.dto;

import lombok.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class OrderResponseDTO {
    private Long orderId;
    private String status;
    private LocalDateTime orderDate;
    private List<OrderItemResponseDTO> items;
    private BigDecimal totalAmount;
}