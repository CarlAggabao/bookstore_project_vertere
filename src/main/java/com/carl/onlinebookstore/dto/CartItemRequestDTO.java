package com.carl.onlinebookstore.dto;

import lombok.*;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class CartItemRequestDTO {
    private Long bookId;
    private Integer quantity;
}
