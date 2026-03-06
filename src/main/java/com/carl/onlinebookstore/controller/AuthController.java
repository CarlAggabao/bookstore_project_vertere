package com.carl.onlinebookstore.controller;

import com.carl.onlinebookstore.dto.LoginRequestDTO;
import com.carl.onlinebookstore.dto.LoginResponseDTO;
import com.carl.onlinebookstore.service.AuthService;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/auth")
public class AuthController {
    private final AuthService authService;

    public AuthController(AuthService authService) {
        this.authService = authService;
    }

    @PostMapping("/login")
    public LoginResponseDTO login(@RequestBody LoginRequestDTO loginRequestDTO){
        return authService.login(loginRequestDTO);
    }
}
