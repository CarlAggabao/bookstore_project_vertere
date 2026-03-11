package com.carl.onlinebookstore.dto;

import com.carl.onlinebookstore.enums.UserRole;
import com.carl.onlinebookstore.enums.UserStatus;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class AdminUserResponseDTO {
    private Long id;
    private String username;
    private UserRole role;
    private UserStatus status;
}