package com.carl.onlinebookstore.dto;

import lombok.*;

import java.math.BigDecimal;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class BookResponseDTO {
    private Long id;
    private String title;
    private String author;
    private BigDecimal price;
    private String description;
    private CategoryResponseDTO category;
}
