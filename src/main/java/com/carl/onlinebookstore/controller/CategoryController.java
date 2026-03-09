package com.carl.onlinebookstore.controller;

import com.carl.onlinebookstore.dto.CategoryResponseDTO;
import com.carl.onlinebookstore.service.BookService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/categories")
public class CategoryController {
    private final BookService bookService;

    public CategoryController(BookService bookService) {
        this.bookService = bookService;
    }

    @GetMapping
    public List<CategoryResponseDTO> getAllCategories(){
        return bookService.getAllCategories();
    }

}
