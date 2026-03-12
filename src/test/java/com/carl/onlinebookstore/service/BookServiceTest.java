package com.carl.onlinebookstore.service;

import com.carl.onlinebookstore.dto.BookResponseDTO;
import com.carl.onlinebookstore.entity.Book;
import com.carl.onlinebookstore.entity.Category;
import com.carl.onlinebookstore.repository.BookRepository;
import com.carl.onlinebookstore.repository.CategoryRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import com.carl.onlinebookstore.enums.BookStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class) // tells JUnit to use Mockito
class BookServiceTest {

    @Mock
    private BookRepository bookRepository; // fake repository

    @Mock
    private CategoryRepository categoryRepository; // fake encoder

    @InjectMocks
    private BookService bookService; // real service with mocks injected

    // ─────────────────────────────────────────
// Test 1: getAllBooks() returns page of books
// ─────────────────────────────────────────
    @Test
    void getAllBooks_ShouldReturnPageOfBooks() {
        // ARRANGE
        Category category = new Category();
        category.setId(1L);
        category.setName("Fiction");

        Book book1 = new Book();
        book1.setId(1L);
        book1.setTitle("The Great Gatsby");
        book1.setAuthor("F. Scott Fitzgerald");
        book1.setPrice(new BigDecimal("12.99"));
        book1.setCategory(category);
        book1.setStatus(BookStatus.ACTIVE);

        Book book2 = new Book();
        book2.setId(2L);
        book2.setTitle("1984");
        book2.setAuthor("George Orwell");
        book2.setPrice(new BigDecimal("10.99"));
        book2.setCategory(category);
        book2.setStatus(BookStatus.ACTIVE);

        // Create a Page object from the list
        Page<Book> bookPage = new PageImpl<>(List.of(book1, book2));

        when(bookRepository.findByStatusNot(
                eq(BookStatus.INACTIVE),
                any(Pageable.class)))
                .thenReturn(bookPage);

        // ACT
        Page<BookResponseDTO> result = bookService.getAllBooks(0, 10);

        // ASSERT
        assertNotNull(result);
        assertEquals(2, result.getTotalElements());
        assertEquals("The Great Gatsby",
                result.getContent().get(0).getTitle());
        assertEquals("1984",
                result.getContent().get(1).getTitle());
    }

    // ─────────────────────────────────────────
    // Test 2: getBookById() returns correct book
    // ─────────────────────────────────────────
    @Test
    void getBookById_ShouldReturnCorrectBook() {
        // ARRANGE
        Category category = new Category();
        category.setId(1L);
        category.setName("Fiction");

        Book book = new Book();
        book.setId(1L);
        book.setTitle("The Great Gatsby");
        book.setAuthor("F. Scott Fitzgerald");
        book.setPrice(new BigDecimal("12.99"));
        book.setCategory(category);

        when(bookRepository.findById(1L))
                .thenReturn(Optional.of(book));

        // ACT
        BookResponseDTO result = bookService.getBookById(1L);

        // ASSERT
        assertNotNull(result);
        assertEquals(1L, result.getId());
        assertEquals("The Great Gatsby", result.getTitle());
        assertEquals("F. Scott Fitzgerald", result.getAuthor());
    }

    // ─────────────────────────────────────────
    // Test 3: getBookById() throws exception when not found
    // ─────────────────────────────────────────
    @Test
    void getBookById_ShouldThrowException_WhenBookNotFound() {
        // ARRANGE - return empty Optional (book doesn't exist)
        when(bookRepository.findById(99L))
                .thenReturn(Optional.empty());

        // ACT & ASSERT
        RuntimeException exception = assertThrows(
                RuntimeException.class,
                () -> bookService.getBookById(99L)
        );

        assertEquals("Book not found with id: 99", exception.getMessage());
    }

    // ─────────────────────────────────────────
// Test 4: searchAndFilter() returns filtered results
// ─────────────────────────────────────────
    @Test
    void searchAndFilter_ShouldReturnFilteredBooks() {
        // ARRANGE
        Category category = new Category();
        category.setId(1L);
        category.setName("Fiction");

        Book book = new Book();
        book.setId(1L);
        book.setTitle("The Great Gatsby");
        book.setAuthor("F. Scott Fitzgerald");
        book.setPrice(new BigDecimal("12.99"));
        book.setCategory(category);
        book.setStatus(BookStatus.ACTIVE);

        Page<Book> bookPage = new PageImpl<>(List.of(book));

        when(bookRepository.searchAndFilter(
                eq("Gatsby"),
                eq((Long) null),
                any(Pageable.class)))
                .thenReturn(bookPage);

        // ACT
        Page<BookResponseDTO> result =
                bookService.searchAndFilter("Gatsby", null, 0, 10);

        // ASSERT
        assertNotNull(result);
        assertEquals(1, result.getTotalElements());
        assertEquals("The Great Gatsby",
                result.getContent().get(0).getTitle());
        verify(bookRepository, times(1))
                .searchAndFilter(
                        eq("Gatsby"),
                        eq((Long) null),
                        any(Pageable.class));
    }
}