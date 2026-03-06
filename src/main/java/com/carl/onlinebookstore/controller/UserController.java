package com.carl.onlinebookstore.controller;

import com.carl.onlinebookstore.dto.UserResponseDTO;
import com.carl.onlinebookstore.entity.User;
import com.carl.onlinebookstore.dto.UserRequestDTO;
import com.carl.onlinebookstore.service.UserService;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/users")
public class UserController {
    private final UserService userService;

    public UserController(UserService userService) {
        this.userService = userService;
    }

    @PostMapping
    public UserResponseDTO createUser(@RequestBody UserRequestDTO userRequestDTO){
        return userService.saveUser(userRequestDTO);
    }
}
