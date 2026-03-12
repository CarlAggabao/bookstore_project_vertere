package com.carl.onlinebookstore.dto;

import lombok.*;

import java.math.BigDecimal;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class CartItemResponseDTO {
    private Long cartItemId;
    private Long bookId;
    private String bookTitle;
    private BigDecimal bookPrice;
    private Integer quantity;
    private BigDecimal totalPrice;
    private Integer bookQuantity;

}
