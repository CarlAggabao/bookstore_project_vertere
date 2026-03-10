package com.carl.onlinebookstore.service;

import com.carl.onlinebookstore.dto.OrderResponseDTO;
import com.carl.onlinebookstore.entity.*;
import com.carl.onlinebookstore.repository.*;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class OrderServiceTest {

    @Mock
    private OrderRepository orderRepository;

    @Mock
    private OrderItemRepository orderItemRepository;

    @Mock
    private CartService cartService;

    @Mock
    private UserRepository userRepository;

    @Mock
    private CartItemRepository cartItemRepository;

    @InjectMocks
    private OrderService orderService;

    // ─────────────────────────────────────────
    // Helper: creates a reusable test user
    // ─────────────────────────────────────────
    private User createTestUser() {
        User user = new User();
        user.setId(1L);
        user.setUsername("carl");
        user.setPassword("hashedPassword");
        return user;
    }

    // ─────────────────────────────────────────
    // Helper: creates a reusable test book
    // ─────────────────────────────────────────
    private Book createTestBook() {
        Category category = new Category();
        category.setId(1L);
        category.setName("Fiction");

        Book book = new Book();
        book.setId(1L);
        book.setTitle("The Great Gatsby");
        book.setAuthor("F. Scott Fitzgerald");
        book.setPrice(new BigDecimal("12.99"));
        book.setCategory(category);
        return book;
    }

    // ─────────────────────────────────────────
    // Test 1: createOrder() successfully creates order
    // ─────────────────────────────────────────
    @Test
    void createOrder_ShouldCreateOrderFromCart() {
        // ARRANGE
        User user = createTestUser();
        Book book = createTestBook();

        CartItem cartItem = new CartItem();
        cartItem.setId(1L);
        cartItem.setBook(book);
        cartItem.setQuantity(2);

        Cart cart = new Cart();
        cart.setId(1L);
        cart.setUser(user);
        cart.setItems(new ArrayList<>(List.of(cartItem)));

        Order savedOrder = new Order();
        savedOrder.setId(1L);
        savedOrder.setUser(user);
        savedOrder.setStatus("CONFIRMED");
        savedOrder.setOrderDate(LocalDateTime.now());
        savedOrder.setTotalAmount(new BigDecimal("25.98"));

        when(userRepository.findByUsername("carl"))
                .thenReturn(Optional.of(user));
        when(cartService.getOrCreateCart("carl"))
                .thenReturn(cart);
        when(orderRepository.save(any(Order.class)))
                .thenAnswer(invocation -> {
                    Order orderArg = invocation.getArgument(0);
                    orderArg.setId(1L); // simulate DB assigning an id
                    return orderArg;
                });
        doNothing().when(cartService).clearCart("carl");

        // ACT
        OrderResponseDTO result = orderService.createOrder("carl");

        // ASSERT
        assertNotNull(result);
        assertEquals("CONFIRMED", result.getStatus());
        assertEquals(1L, result.getOrderId());

        // Verify order was saved
        verify(orderRepository, times(2)).save(any(Order.class));

        // Verify order items were saved
        verify(orderItemRepository, times(1)).saveAll(anyList());

        // Verify cart was cleared
        verify(cartService, times(1)).clearCart("carl");
    }

    // ─────────────────────────────────────────
    // Test 2: createOrder() throws when cart empty
    // ─────────────────────────────────────────
    @Test
    void createOrder_ShouldThrowException_WhenCartIsEmpty() {
        // ARRANGE
        User user = createTestUser();

        Cart emptyCart = new Cart();
        emptyCart.setId(1L);
        emptyCart.setUser(user);
        emptyCart.setItems(new ArrayList<>()); // empty cart!

        when(userRepository.findByUsername("carl"))
                .thenReturn(Optional.of(user));
        when(cartService.getOrCreateCart("carl"))
                .thenReturn(emptyCart);

        // ACT & ASSERT
        RuntimeException exception = assertThrows(
                RuntimeException.class,
                () -> orderService.createOrder("carl")
        );

        assertEquals("Cart is empty!", exception.getMessage());

        // Verify order was never saved
        verify(orderRepository, never()).save(any(Order.class));
    }

    // ─────────────────────────────────────────
    // Test 3: getOrderHistory() returns orders
    // ─────────────────────────────────────────
    @Test
    void getOrderHistory_ShouldReturnListOfOrders() {
        // ARRANGE
        User user = createTestUser();

        Order order1 = new Order();
        order1.setId(1L);
        order1.setUser(user);
        order1.setStatus("CONFIRMED");
        order1.setOrderDate(LocalDateTime.now());
        order1.setTotalAmount(new BigDecimal("25.98"));
        order1.setItems(new ArrayList<>());

        Order order2 = new Order();
        order2.setId(2L);
        order2.setUser(user);
        order2.setStatus("CONFIRMED");
        order2.setOrderDate(LocalDateTime.now().minusDays(1));
        order2.setTotalAmount(new BigDecimal("14.99"));
        order2.setItems(new ArrayList<>());

        when(userRepository.findByUsername("carl"))
                .thenReturn(Optional.of(user));
        when(orderRepository.findByUserOrderByOrderDateDesc(user))
                .thenReturn(List.of(order1, order2));

        // ACT
        List<OrderResponseDTO> result = orderService.getOrderHistory("carl");

        // ASSERT
        assertNotNull(result);
        assertEquals(2, result.size());
        assertEquals(1L, result.get(0).getOrderId());
        assertEquals(2L, result.get(1).getOrderId());
        assertEquals("CONFIRMED", result.get(0).getStatus());
    }
}
