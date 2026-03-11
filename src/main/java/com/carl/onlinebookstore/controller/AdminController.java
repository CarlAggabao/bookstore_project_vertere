package com.carl.onlinebookstore.controller;

import com.carl.onlinebookstore.dto.*;
import com.carl.onlinebookstore.service.AdminService;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/admin")
public class AdminController {
    private final AdminService adminService;

    public AdminController(AdminService adminService) {
        this.adminService = adminService;
    }

    // ─────────────────────────────────────────
    // USER MANAGEMENT
    // ─────────────────────────────────────────

    @GetMapping("/users")
    public List<AdminUserResponseDTO> getAllUsers() {
        return adminService.getAllUsers();
    }

    @GetMapping("/users/{id}")
    public AdminUserResponseDTO getUserById(@PathVariable Long id) {
        return adminService.getUserById(id);
    }

    @PutMapping("/users/{id}/role")
    public AdminUserResponseDTO updateUserRole(
            @PathVariable Long id,
            @RequestBody UpdateUserRoleDTO request) {
        return adminService.updateUserRole(id, request);
    }

    @PutMapping("/users/{id}/status")
    public AdminUserResponseDTO updateUserStatus(
            @PathVariable Long id,
            @RequestBody UpdateUserStatusDTO request) {
        return adminService.updateUserStatus(id, request);
    }

    @GetMapping("/books")
    public List<BookResponseDTO> getAllBooksAdmin() {
        return adminService.getAllBooksAdmin();
    }

    @PostMapping("/books")
    public BookResponseDTO createBook(@RequestBody BookRequestDTO request) {
        return adminService.createBook(request);
    }

    @PutMapping("/books/{id}")
    public BookResponseDTO updateBook(
            @PathVariable Long id,
            @RequestBody BookRequestDTO request) {
        return adminService.updateBook(id, request);
    }

    @PutMapping("/books/{id}/status")
    public BookResponseDTO updateBookStatus(
            @PathVariable Long id,
            @RequestBody UpdateBookStatusDTO request) {
        return adminService.updateBookStatus(id, request);
    }

    @PutMapping("/books/{id}/archive")
    public BookResponseDTO archiveBook(@PathVariable Long id) {
        return adminService.archiveBook(id);
    }

    @PutMapping("/books/{id}/restore")
    public BookResponseDTO restoreBook(@PathVariable Long id) {
        return adminService.restoreBook(id);
    }

    // ─────────────────────────────────────────
    // CATEGORY MANAGEMENT
    // ─────────────────────────────────────────

    @GetMapping("/categories")
    public List<CategoryResponseDTO> getAllCategories() {
        return adminService.getAllCategories();
    }

    @PostMapping("/categories")
    public CategoryResponseDTO createCategory(
            @RequestBody CategoryRequestDTO request) {
        return adminService.createCategory(request);
    }

    @PutMapping("/categories/{id}")
    public CategoryResponseDTO updateCategory(
            @PathVariable Long id,
            @RequestBody CategoryRequestDTO request) {
        return adminService.updateCategory(id, request);
    }

    @DeleteMapping("/categories/{id}")
    public void deleteCategory(@PathVariable Long id) {
        adminService.deleteCategory(id);
    }
}