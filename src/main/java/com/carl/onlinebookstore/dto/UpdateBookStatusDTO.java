package com.carl.onlinebookstore.dto;

import com.carl.onlinebookstore.enums.BookStatus;
import lombok.*;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class UpdateBookStatusDTO {
    private BookStatus status;
}
