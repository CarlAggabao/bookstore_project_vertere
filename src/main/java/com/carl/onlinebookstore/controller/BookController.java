package com.carl.onlinebookstore.controller;

import com.carl.onlinebookstore.dto.BookResponseDTO;
import com.carl.onlinebookstore.service.BookService;
import org.springframework.data.domain.Page;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/books")
public class BookController {
    private final BookService bookService;

    public BookController(BookService bookService) {
        this.bookService = bookService;
    }

//    @GetMapping
//    public List<BookResponseDTO> getAllBooks(){
//        return bookService.getAllBooks();
//    }

    @GetMapping
    public Page<BookResponseDTO> getAllBooks(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "5") int size) {
        return bookService.getAllBooks(page, size);
    }

    @GetMapping("/{id}")
    public BookResponseDTO getBookById(@PathVariable Long id){
        return bookService.getBookById(id);
    }

//    @GetMapping("/filter")
//    public List<BookResponseDTO> filterByCategories(@RequestParam Long id){
//        return bookService.filterByCategory(id);
//    }
//
//    @GetMapping("/search")
//    public List<BookResponseDTO> searchBooks(@RequestParam String keyword){
//        return bookService.searchBooks(keyword);
//    }

//    @GetMapping("/search")
//    public List<BookResponseDTO> searchAndFilter(
//            @RequestParam(required = false) String keyword,
//            @RequestParam(required = false) Long categoryId) {
//        return bookService.searchAndFilter(keyword, categoryId);
//    }

    @GetMapping("/search")
    public Page<BookResponseDTO> searchAndFilter(
            @RequestParam(required = false) String keyword,
            @RequestParam(required = false) Long categoryId,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "5") int size) {
        return bookService.searchAndFilter(keyword, categoryId, page, size);
    }
}
