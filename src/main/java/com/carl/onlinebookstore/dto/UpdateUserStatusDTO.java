package com.carl.onlinebookstore.dto;

import com.carl.onlinebookstore.enums.UserStatus;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class UpdateUserStatusDTO {
    private UserStatus status;
}