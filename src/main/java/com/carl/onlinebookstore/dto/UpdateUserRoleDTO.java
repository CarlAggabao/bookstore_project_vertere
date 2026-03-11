package com.carl.onlinebookstore.dto;

import com.carl.onlinebookstore.enums.UserRole;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class UpdateUserRoleDTO {
    private UserRole role;
}