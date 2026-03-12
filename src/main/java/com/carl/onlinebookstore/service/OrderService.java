package com.carl.onlinebookstore.service;

import com.carl.onlinebookstore.dto.OrderItemResponseDTO;
import com.carl.onlinebookstore.dto.OrderResponseDTO;
import com.carl.onlinebookstore.entity.*;
import com.carl.onlinebookstore.enums.BookStatus;
import com.carl.onlinebookstore.repository.*;
import org.springframework.stereotype.Service;
//import jakarta.transaction.Transactional;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class OrderService {
    private final OrderRepository orderRepository;
    private final OrderItemRepository orderItemRepository;
    private final CartService cartService;
    private final UserRepository userRepository;
    private final CartItemRepository cartItemRepository;
    private final BookRepository bookRepository;

    public OrderService(OrderRepository orderRepository,
                        OrderItemRepository orderItemRepository,
                        CartService cartService,
                        UserRepository userRepository, CartItemRepository cartItemRepository, BookRepository bookRepository) {
        this.orderRepository = orderRepository;
        this.orderItemRepository = orderItemRepository;
        this.cartService = cartService;
        this.userRepository = userRepository;
        this.cartItemRepository = cartItemRepository;
        this.bookRepository = bookRepository;
    }

    // ─────────────────────────────────────────
    // Creates an order from the user's cart
    // ─────────────────────────────────────────
    @Transactional
    public OrderResponseDTO createOrder(String username) {
        // Step 1: Find the user
        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new RuntimeException("User not found: " + username));

        // Step 2: Get the user's cart
        Cart cart = cartService.getOrCreateCart(username);

        // Step 3: Check if cart is empty
        if (cart.getItems().isEmpty()) {
            throw new RuntimeException("Cart is empty!");
        }

        // Step 3.5: Check book availability ← ADD THIS!
        cart.getItems().forEach(cartItem -> {
            Book book = cartItem.getBook();

            // Check if book is available
            if (book.getStatus() == BookStatus.INACTIVE) {
                throw new RuntimeException(
                        book.getTitle() + " is no longer available!"
                );
            }

            if (book.getStatus() == BookStatus.OUT_OF_STOCK) {
                throw new RuntimeException(
                        book.getTitle() + " is out of stock!"
                );
            }

            // Check if quantity is sufficient
            if (book.getQuantity() < cartItem.getQuantity()) {
                throw new RuntimeException(
                        "Insufficient quantity for " + book.getTitle() +
                                ". Available: " + book.getQuantity()
                );
            }
        });

        // Step 4: Create new Order
        Order order = new Order();
        order.setUser(user);
        order.setOrderDate(LocalDateTime.now());
        order.setStatus("CONFIRMED");
        order.setTotalAmount(BigDecimal.ZERO); // will update after items are added
        orderRepository.save(order);

        // Step 5: Convert each CartItem → OrderItem
        List<OrderItem> orderItems = cart.getItems().stream()
                .map(cartItem -> {
                    OrderItem orderItem = new OrderItem();
                    orderItem.setOrder(order);
                    orderItem.setBook(cartItem.getBook());
                    orderItem.setQuantity(cartItem.getQuantity());
                    orderItem.setPrice(cartItem.getBook().getPrice()); // price snapshot!
                    orderItem.setBookTitle(cartItem.getBook().getTitle()); // title snapshot!
                    return orderItem;
                })
                .collect(Collectors.toList());

        // Step 6: Save all order items
        orderItemRepository.saveAll(orderItems);

        // Step 6.5: Update book quantities ← ADD THIS!
        orderItems.forEach(orderItem -> {
            Book book = orderItem.getBook();

            // Decrement quantity
            int newQuantity = book.getQuantity() - orderItem.getQuantity();
            book.setQuantity(newQuantity);

            // Auto mark as OUT_OF_STOCK if quantity hits 0
            if (newQuantity <= 0) {
                book.setStatus(BookStatus.OUT_OF_STOCK);
            }

            bookRepository.save(book);
        });

        // Step 7: Calculate and update total amount
        BigDecimal totalAmount = orderItems.stream()
                .map(item -> item.getPrice()
                        .multiply(BigDecimal.valueOf(item.getQuantity())))
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        order.setTotalAmount(totalAmount);
        orderRepository.save(order);

        // Step 8: Clear the cart after order is created
        cartService.clearCart(username);

        // Step 9: Return OrderResponseDTO
        return mapToOrderResponseDTO(order, orderItems);
    }

    // ─────────────────────────────────────────
    // Gets all orders for a user (order history)
    // ─────────────────────────────────────────
    public List<OrderResponseDTO> getOrderHistory(String username) {
        // Step 1: Find the user
        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new RuntimeException("User not found: " + username));

        // Step 2: Fetch all orders sorted by date
        return orderRepository.findByUserOrderByOrderDateDesc(user)
                .stream()
                .map(order -> mapToOrderResponseDTO(order, order.getItems()))
                .collect(Collectors.toList());
    }

    // ─────────────────────────────────────────
    // Helper: Maps Order + OrderItems → DTO
    // ─────────────────────────────────────────
    private OrderResponseDTO mapToOrderResponseDTO(Order order, List<OrderItem> items) {
        // Map each OrderItem → OrderItemResponseDTO
        List<OrderItemResponseDTO> itemDTOs = items.stream()
                .map(item -> {
                    OrderItemResponseDTO dto = new OrderItemResponseDTO();
                    dto.setBookId(item.getBook().getId());
                    dto.setBookTitle(item.getBook().getTitle());
                    dto.setQuantity(item.getQuantity());
                    dto.setPrice(item.getPrice());
                    dto.setTotalPrice(item.getPrice()
                            .multiply(BigDecimal.valueOf(item.getQuantity())));
                    dto.setBookTitle(item.getBookTitle());
                    return dto;
                })
                .collect(Collectors.toList());

        // Build OrderResponseDTO
        OrderResponseDTO dto = new OrderResponseDTO();
        dto.setOrderId(order.getId());
        dto.setStatus(order.getStatus());
        dto.setOrderDate(order.getOrderDate());
        dto.setItems(itemDTOs);
        dto.setTotalAmount(order.getTotalAmount());
        return dto;
    }
}