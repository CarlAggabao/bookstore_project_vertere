package com.carl.onlinebookstore.service;

import com.carl.onlinebookstore.dto.UserRequestDTO;
import com.carl.onlinebookstore.dto.UserResponseDTO;
import com.carl.onlinebookstore.entity.User;
import com.carl.onlinebookstore.repository.UserRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.password.PasswordEncoder;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class) // tells JUnit to use Mockito
class UserServiceTest {

    @Mock
    private UserRepository userRepository; // fake repository

    @Mock
    private PasswordEncoder passwordEncoder; // fake encoder

    @InjectMocks
    private UserService userService; // real service with mocks injected

    @Test
    void saveUser_ShouldReturnCorrectUsername() {
        // ─────────────────────────────────────────
        // 1. ARRANGE - set up test data
        // ─────────────────────────────────────────
        UserRequestDTO request = new UserRequestDTO("carl", "password123");

        User savedUser = new User();
        savedUser.setId(1L);
        savedUser.setUsername("carl");
        savedUser.setPassword("hashedPassword");

        // Tell mock what to return when called
        when(passwordEncoder.encode("password123"))
                .thenReturn("hashedPassword");
        when(userRepository.save(any(User.class)))
                .thenReturn(savedUser);

        // ─────────────────────────────────────────
        // 2. ACT - call the method
        // ─────────────────────────────────────────
        UserResponseDTO result = userService.saveUser(request);

        // ─────────────────────────────────────────
        // 3. ASSERT - verify the result
        // ─────────────────────────────────────────
        assertNotNull(result);
        assertEquals("carl", result.getUsername());
        assertEquals(1L, result.getId());
    }

    @Test
    void saveUser_ShouldHashPasswordBeforeSaving() {
        // ARRANGE
        UserRequestDTO request = new UserRequestDTO("carl", "password123");

        User savedUser = new User();
        savedUser.setId(1L);
        savedUser.setUsername("carl");
        savedUser.setPassword("hashedPassword");

        when(passwordEncoder.encode("password123"))
                .thenReturn("hashedPassword");
        when(userRepository.save(any(User.class)))
                .thenReturn(savedUser);

        // ACT
        userService.saveUser(request);

        // ASSERT - verify encode() was called once with correct password
        verify(passwordEncoder, times(1)).encode("password123");
    }

    @Test
    void saveUser_ShouldSaveUserToRepository() {
        // ARRANGE
        UserRequestDTO request = new UserRequestDTO("carl", "password123");

        User savedUser = new User();
        savedUser.setId(1L);
        savedUser.setUsername("carl");
        savedUser.setPassword("hashedPassword");

        when(passwordEncoder.encode(anyString()))
                .thenReturn("hashedPassword");
        when(userRepository.save(any(User.class)))
                .thenReturn(savedUser);

        // ACT
        userService.saveUser(request);

        // ASSERT - verify save() was called once
        verify(userRepository, times(1)).save(any(User.class));
    }
}