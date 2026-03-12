package com.carl.onlinebookstore.controller;

import com.carl.onlinebookstore.dto.CartItemRequestDTO;
import com.carl.onlinebookstore.dto.CartResponseDTO;
import com.carl.onlinebookstore.service.CartService;
import org.springframework.web.bind.annotation.*;

import java.security.Principal;

@RestController
@RequestMapping("/api/cart")
public class CartController {
    private final CartService cartService;

    public CartController(CartService cartService) {
        this.cartService = cartService;
    }

    // GET /api/cart → returns current user's cart
    @GetMapping
    public CartResponseDTO getCart(Principal principal) {
        return cartService.getCart(principal.getName());
    }

    // POST /api/cart/add → adds book to cart
    @PostMapping("/add")
    public CartResponseDTO addToCart(
            @RequestBody CartItemRequestDTO request,
            Principal principal) {
        return cartService.addToCart(request, principal.getName());
    }

    @PutMapping("/{cartItemId}/decrease")
    public CartResponseDTO decreaseQuantity(
            @PathVariable Long cartItemId,
            Principal principal) {
        return cartService.decreaseQuantity(cartItemId, principal.getName());
    }

    // DELETE /api/cart/{itemId} → removes item from cart
    @DeleteMapping("/{itemId}")
    public CartResponseDTO removeFromCart(
            @PathVariable Long itemId,
            Principal principal) {
        return cartService.removeFromCart(itemId, principal.getName());
    }
}