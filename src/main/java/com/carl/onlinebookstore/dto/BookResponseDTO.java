package com.carl.onlinebookstore.dto;

import com.carl.onlinebookstore.enums.BookStatus;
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
    private BookStatus status;
    private Integer quantity;
}
