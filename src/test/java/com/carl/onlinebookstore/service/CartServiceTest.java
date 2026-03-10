package com.carl.onlinebookstore.service;

import com.carl.onlinebookstore.dto.CartItemRequestDTO;
import com.carl.onlinebookstore.dto.CartResponseDTO;
import com.carl.onlinebookstore.entity.*;
import com.carl.onlinebookstore.repository.*;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class) // tells JUnit to use Mockito
class CartServiceTest {

    @Mock
    private CartRepository cartRepository; // fake repository

    @Mock
    private CartItemRepository cartItemRepository;

    @Mock
    private UserRepository userRepository;

    @Mock
    private BookRepository bookRepository;

    @InjectMocks
    private CartService cartService; // ← should be CartService!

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
    // Test 1: getCart() returns cart with items
    // ─────────────────────────────────────────
    @Test
    void getCart_ShouldReturnCartWithItems() {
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

        when(userRepository.findByUsername("carl"))
                .thenReturn(Optional.of(user));
        when(cartRepository.findByUser(user))
                .thenReturn(Optional.of(cart));

        // ACT
        CartResponseDTO result = cartService.getCart("carl");

        // ASSERT
        assertNotNull(result);
        assertEquals(1L, result.getCartId());
        assertEquals(1, result.getItems().size());
        assertEquals("The Great Gatsby", result.getItems().get(0).getBookTitle());
        assertEquals(2, result.getItems().get(0).getQuantity());
    }

    // ─────────────────────────────────────────
    // Test 2: addToCart() adds new item
    // ─────────────────────────────────────────
    @Test
    void addToCart_ShouldAddNewItemToCart() {
        // ARRANGE
        User user = createTestUser();
        Book book = createTestBook();

        Cart cart = new Cart();
        cart.setId(1L);
        cart.setUser(user);
        cart.setItems(new ArrayList<>());

        CartItemRequestDTO request = new CartItemRequestDTO(1L, 2);

        when(userRepository.findByUsername("carl"))
                .thenReturn(Optional.of(user));
        when(cartRepository.findByUser(user))
                .thenReturn(Optional.of(cart));
        when(bookRepository.findById(1L))
                .thenReturn(Optional.of(book));
        when(cartItemRepository.findByCartAndBook(cart, book))
                .thenReturn(Optional.empty()); // book not in cart yet!

        CartItem savedItem = new CartItem();
        savedItem.setId(1L);
        savedItem.setBook(book);
        savedItem.setQuantity(2);

        when(cartItemRepository.save(any(CartItem.class)))
                .thenReturn(savedItem);

        // ACT
        CartResponseDTO result = cartService.addToCart(request, "carl");

        // ASSERT
        assertNotNull(result);
        verify(cartItemRepository, times(1)).save(any(CartItem.class));
    }

    // ─────────────────────────────────────────
    // Test 3: addToCart() increments quantity
    // ─────────────────────────────────────────
    @Test
    void addToCart_ShouldIncrementQuantity_WhenBookAlreadyInCart() {
        // ARRANGE
        User user = createTestUser();
        Book book = createTestBook();

        Cart cart = new Cart();
        cart.setId(1L);
        cart.setUser(user);
        cart.setItems(new ArrayList<>());

        // Book already in cart with quantity 2
        CartItem existingItem = new CartItem();
        existingItem.setId(1L);
        existingItem.setBook(book);
        existingItem.setQuantity(2);

        CartItemRequestDTO request = new CartItemRequestDTO(1L, 1);

        when(userRepository.findByUsername("carl"))
                .thenReturn(Optional.of(user));
        when(cartRepository.findByUser(user))
                .thenReturn(Optional.of(cart));
        when(bookRepository.findById(1L))
                .thenReturn(Optional.of(book));
        when(cartItemRepository.findByCartAndBook(cart, book))
                .thenReturn(Optional.of(existingItem)); // book already in cart!
        when(cartItemRepository.save(any(CartItem.class)))
                .thenReturn(existingItem);

        // ACT
        cartService.addToCart(request, "carl");

        // ASSERT - quantity should now be 3 (2 existing + 1 new)
        assertEquals(3, existingItem.getQuantity());
        verify(cartItemRepository, times(1)).save(existingItem);
    }

    // ─────────────────────────────────────────
    // Test 4: removeFromCart() removes item
    // ─────────────────────────────────────────
    @Test
    void removeFromCart_ShouldRemoveItemAndReturnUpdatedCart() {
        // ARRANGE
        User user = createTestUser();

        Cart cart = new Cart();
        cart.setId(1L);
        cart.setUser(user);
        cart.setItems(new ArrayList<>());

        CartItem cartItem = new CartItem();
        cartItem.setId(1L);

        when(cartItemRepository.findById(1L))
                .thenReturn(Optional.of(cartItem));
        when(userRepository.findByUsername("carl"))
                .thenReturn(Optional.of(user));
        when(cartRepository.findByUser(user))
                .thenReturn(Optional.of(cart));

        // ACT
        cartService.removeFromCart(1L, "carl");

        // ASSERT - verify delete was called!
        verify(cartItemRepository, times(1)).delete(cartItem);
    }
}