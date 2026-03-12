package com.carl.onlinebookstore.service;

import com.carl.onlinebookstore.dto.CartItemRequestDTO;
import com.carl.onlinebookstore.dto.CartItemResponseDTO;
import com.carl.onlinebookstore.dto.CartResponseDTO;
import com.carl.onlinebookstore.entity.Cart;
import com.carl.onlinebookstore.entity.CartItem;
import com.carl.onlinebookstore.entity.User;
import com.carl.onlinebookstore.entity.Book;
import com.carl.onlinebookstore.repository.BookRepository;
import com.carl.onlinebookstore.repository.CartItemRepository;
import com.carl.onlinebookstore.repository.CartRepository;
import com.carl.onlinebookstore.repository.UserRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class CartService {
    private final CartRepository cartRepository;
    private final CartItemRepository cartItemRepository;
    private final UserRepository userRepository;
    private final BookRepository bookRepository;

    public CartService(CartRepository cartRepository, CartItemRepository cartItemRepository, UserRepository userRepository, BookRepository bookRepository) {
        this.cartRepository = cartRepository;
        this.cartItemRepository = cartItemRepository;
        this.userRepository = userRepository;
        this.bookRepository = bookRepository;
    }

    public Cart getOrCreateCart(String username){
        // 1. Find the user by username
        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new RuntimeException("User not found: " + username));

        // 2. Find existing cart or create new one
        return cartRepository.findByUser(user)
                .orElseGet(() -> {
                    Cart newCart = new Cart();
                    newCart.setUser(user);
                    return cartRepository.save(newCart);
                });
    }

    public CartResponseDTO getCart(String username) {
        // Step 1: Get the cart
        Cart cart = getOrCreateCart(username);

        // Step 2: Map each CartItem → CartItemResponseDTO
        List<CartItemResponseDTO> itemDTOs = cart.getItems()
                .stream()
                .map(item -> {
                    CartItemResponseDTO dto = new CartItemResponseDTO();
                    dto.setCartItemId(item.getId());
                    dto.setBookId(item.getBook().getId());
                    dto.setBookTitle(item.getBook().getTitle());
                    dto.setBookPrice(item.getBook().getPrice());
                    dto.setQuantity(item.getQuantity());
                    // Calculate totalPrice per item
                    dto.setTotalPrice(item.getBook().getPrice()
                            .multiply(BigDecimal.valueOf(item.getQuantity())));
                    dto.setBookQuantity(item.getBook().getQuantity());
                    return dto;
                })
                .collect(Collectors.toList());

        // Step 3: Calculate grandTotal by summing all totalPrices
        BigDecimal grandTotal = itemDTOs.stream()
                .map(CartItemResponseDTO::getTotalPrice)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        // Step 4: Build and return CartResponseDTO
        CartResponseDTO response = new CartResponseDTO();
        response.setCartId(cart.getId());
        response.setItems(itemDTOs);
        response.setGrandTotal(grandTotal);
        return response;
    }

    public CartResponseDTO addToCart(CartItemRequestDTO request, String username) {
        // Step 1: Get or create the cart
        Cart cart = getOrCreateCart(username);

        // Step 2: Find the book being added
        Book book = bookRepository.findById(request.getBookId())
                .orElseThrow(() -> new RuntimeException("Book not found"));

        // Step 3: Check if book already exists in cart
        CartItem cartItem = cartItemRepository.findByCartAndBook(cart, book)
                .orElseGet(() -> {
                    // Book not in cart yet → create new CartItem
                    CartItem newItem = new CartItem();
                    newItem.setCart(cart);
                    newItem.setBook(book);
                    newItem.setQuantity(0); // start at 0, will increment below
                    return newItem;
                });

        int requestedQty = cartItem.getQuantity() + request.getQuantity();
        if (requestedQty > book.getQuantity()) {
            throw new RuntimeException(
                    "Cannot add more than available stock. Available: "
                            + (book.getQuantity() - cartItem.getQuantity()));
        }

        // Step 4: Increment quantity
        cartItem.setQuantity(cartItem.getQuantity() + request.getQuantity());
        cartItemRepository.save(cartItem);

        // Step 5: Return updated cart
        return getCart(username);
    }

    public CartResponseDTO decreaseQuantity(Long cartItemId, String username) {
        CartItem cartItem = cartItemRepository.findById(cartItemId)
                .orElseThrow(() -> new RuntimeException("Cart item not found"));

        // If quantity is 1 → remove item entirely
        if (cartItem.getQuantity() <= 1) {
            cartItemRepository.delete(cartItem);
        } else {
            // Decrease quantity by 1
            cartItem.setQuantity(cartItem.getQuantity() - 1);
            cartItemRepository.save(cartItem);
        }

        return getCart(username);
    }

    public CartResponseDTO removeFromCart(Long cartItemId, String username) {
        // Step 1: Find the cart item
        CartItem cartItem = cartItemRepository.findById(cartItemId)
                .orElseThrow(() -> new RuntimeException("Cart item not found"));

        // Step 2: Delete it
        cartItemRepository.delete(cartItem);

        // Step 3: Return updated cart
        return getCart(username);
    }

    @Transactional
    public void clearCart(String username) {
        Cart cart = getOrCreateCart(username);
        cartItemRepository.deleteAll(cart.getItems());
        cart.getItems().clear();
    }
}
