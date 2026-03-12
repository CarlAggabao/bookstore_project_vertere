package com.carl.onlinebookstore.service;

import com.carl.onlinebookstore.dto.*;
import com.carl.onlinebookstore.entity.User;
import com.carl.onlinebookstore.enums.BookStatus;
import com.carl.onlinebookstore.entity.Book;
import com.carl.onlinebookstore.entity.Category;
import com.carl.onlinebookstore.repository.BookRepository;
import com.carl.onlinebookstore.repository.CategoryRepository;
import com.carl.onlinebookstore.repository.UserRepository;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Service
public class AdminService {
    private final UserRepository userRepository;
    private final BookRepository bookRepository;
    private final CategoryRepository categoryRepository;

    public AdminService(UserRepository userRepository,
                        BookRepository bookRepository,
                        CategoryRepository categoryRepository) {
        this.userRepository = userRepository;
        this.bookRepository = bookRepository;
        this.categoryRepository = categoryRepository;
    }

    // ─────────────────────────────────────────
    // USER MANAGEMENT
    // ─────────────────────────────────────────

    public List<AdminUserResponseDTO> getAllUsers() {
        return userRepository.findAll()
                .stream()
                .map(user -> new AdminUserResponseDTO(
                        user.getId(),
                        user.getUsername(),
                        user.getRole(),
                        user.getStatus()
                ))
                .collect(Collectors.toList());
    }

    public AdminUserResponseDTO getUserById(Long id) {
        User user = userRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("User not found: " + id));
        return new AdminUserResponseDTO(
                user.getId(),
                user.getUsername(),
                user.getRole(),
                user.getStatus()
        );
    }

    public AdminUserResponseDTO updateUserRole(Long id, UpdateUserRoleDTO request) {
        User user = userRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("User not found: " + id));
        user.setRole(request.getRole());
        userRepository.save(user);
        return new AdminUserResponseDTO(
                user.getId(),
                user.getUsername(),
                user.getRole(),
                user.getStatus()
        );
    }

    public AdminUserResponseDTO updateUserStatus(Long id, UpdateUserStatusDTO request) {
        User user = userRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("User not found: " + id));
        user.setStatus(request.getStatus());
        userRepository.save(user);
        return new AdminUserResponseDTO(
                user.getId(),
                user.getUsername(),
                user.getRole(),
                user.getStatus()
        );
    }

    // ─────────────────────────────────────────
    // BOOK MANAGEMENT
    // ─────────────────────────────────────────

    public List<BookResponseDTO> getAllBooksAdmin() {
        // Admin sees ALL books including INACTIVE
        return bookRepository.findAll()
                .stream()
                .map(this::mapToBookResponseDTO)
                .collect(Collectors.toList());
    }

    public BookResponseDTO createBook(BookRequestDTO request) {
        // Find category
        Category category = categoryRepository.findById(request.getCategoryId())
                .orElseThrow(() -> new RuntimeException("Category not found"));

        // Create new book
//        Book book = new Book();
//        book.setTitle(request.getTitle());
//        book.setAuthor(request.getAuthor());
//        book.setPrice(request.getPrice());
//        book.setDescription(request.getDescription());
//        book.setCategory(category);
//        book.setQuantity(request.getQuantity());
//        book.setStatus(BookStatus.ACTIVE);

        Book book = Book.builder()
                .title(request.getTitle())
                .author(request.getAuthor())
                .price(request.getPrice())
                .description(request.getDescription())
                .category(category)
                .quantity(request.getQuantity())
                // ← Auto status on create!
                .status(request.getQuantity() <= 0
                        ? BookStatus.OUT_OF_STOCK
                        : BookStatus.ACTIVE)
                .build();

        bookRepository.save(book);
        return mapToBookResponseDTO(book);
    }

    public BookResponseDTO updateBook(Long id, BookRequestDTO request) {
        Book book = bookRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Book not found: " + id));

        Category category = categoryRepository.findById(request.getCategoryId())
                .orElseThrow(() -> new RuntimeException("Category not found"));

        book.setTitle(request.getTitle());
        book.setAuthor(request.getAuthor());
        book.setPrice(request.getPrice());
        book.setDescription(request.getDescription());
        book.setCategory(category);
        book.setQuantity(request.getQuantity());

        // ← Auto update status based on quantity!
        if (request.getQuantity() <= 0) {
            book.setStatus(BookStatus.OUT_OF_STOCK);
        } else if (book.getStatus() == BookStatus.OUT_OF_STOCK
                && request.getQuantity() > 0) {
            book.setStatus(BookStatus.ACTIVE);
        }

        bookRepository.save(book);
        return mapToBookResponseDTO(book);
    }

    public BookResponseDTO updateBookStatus(Long id, UpdateBookStatusDTO request) {
        Book book = bookRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Book not found: " + id));

        book.setStatus(request.getStatus());
        bookRepository.save(book);
        return mapToBookResponseDTO(book);
    }

    public BookResponseDTO archiveBook(Long id) {
        Book book = bookRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Book not found: " + id));

        // Soft delete → set to INACTIVE instead of deleting!
        book.setStatus(BookStatus.INACTIVE);
        bookRepository.save(book);
        return mapToBookResponseDTO(book);
    }

    public BookResponseDTO restoreBook(Long id) {
        Book book = bookRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Book not found: " + id));

        book.setStatus(BookStatus.ACTIVE);
        bookRepository.save(book);
        return mapToBookResponseDTO(book);
    }

    // ─────────────────────────────────────────
    // Helper: maps Book entity → BookResponseDTO
    // ─────────────────────────────────────────
    private BookResponseDTO mapToBookResponseDTO(Book book) {
        BookResponseDTO dto = new BookResponseDTO();
        dto.setId(book.getId());
        dto.setTitle(book.getTitle());
        dto.setAuthor(book.getAuthor());
        dto.setPrice(book.getPrice());
        dto.setDescription(book.getDescription());
        dto.setCategory(new CategoryResponseDTO(
                book.getCategory().getId(),
                book.getCategory().getName()
        ));
        dto.setStatus(book.getStatus());
        dto.setQuantity(book.getQuantity());
        return dto;
    }

    // ─────────────────────────────────────────
    // CATEGORY MANAGEMENT
    // ─────────────────────────────────────────

    public List<CategoryResponseDTO> getAllCategories() {
        return categoryRepository.findAll()
                .stream()
                .map(category -> new CategoryResponseDTO(
                        category.getId(),
                        category.getName()
                ))
                .collect(Collectors.toList());
    }

    public CategoryResponseDTO createCategory(CategoryRequestDTO request) {
        // Check if category already exists
        if (categoryRepository.findByName(request.getName()).isPresent()) {
            throw new RuntimeException(
                    "Category already exists: " + request.getName()
            );
        }

        Category category = new Category();
        category.setName(request.getName());
        categoryRepository.save(category);

        return new CategoryResponseDTO(
                category.getId(),
                category.getName()
        );
    }

    public CategoryResponseDTO updateCategory(Long id, CategoryRequestDTO request) {
        Category category = categoryRepository.findById(id)
                .orElseThrow(() ->
                        new RuntimeException("Category not found: " + id));

        category.setName(request.getName());
        categoryRepository.save(category);

        return new CategoryResponseDTO(
                category.getId(),
                category.getName()
        );
    }

    public void deleteCategory(Long id) {
        Category category = categoryRepository.findById(id)
                .orElseThrow(() ->
                        new RuntimeException("Category not found: " + id));

        // Guard clause - check if any books are using this category
        List<Book> booksInCategory = bookRepository.findAll()
                .stream()
                .filter(book -> book.getCategory().getId().equals(id))
                .collect(Collectors.toList());

        if (!booksInCategory.isEmpty()) {
            throw new RuntimeException(
                    "Cannot delete category with existing books! " +
                            "Move or archive the books first."
            );
        }

        categoryRepository.delete(category);
    }
}