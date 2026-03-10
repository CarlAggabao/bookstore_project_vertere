package com.carl.onlinebookstore.dto;

import lombok.*;
import java.math.BigDecimal;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class OrderItemResponseDTO {
    private Long bookId;
    private String bookTitle;
    private Integer quantity;
    private BigDecimal price;        // price at time of order
    private BigDecimal totalPrice;   // price * quantity
}