package com.carl.onlinebookstore.controller;

import com.carl.onlinebookstore.dto.OrderResponseDTO;
import com.carl.onlinebookstore.service.OrderService;
import org.springframework.web.bind.annotation.*;

import java.security.Principal;
import java.util.List;

@RestController
@RequestMapping("/api/orders")
public class OrderController {

    private final OrderService orderService;

    public OrderController(OrderService orderService) {
        this.orderService = orderService;
    }

    // POST /api/orders → creates order from cart
    @PostMapping
    public OrderResponseDTO createOrder(Principal principal) {
        return orderService.createOrder(principal.getName());
    }

    // GET /api/orders → returns order history
    @GetMapping
    public List<OrderResponseDTO> getOrderHistory(Principal principal) {
        return orderService.getOrderHistory(principal.getName());
    }
}