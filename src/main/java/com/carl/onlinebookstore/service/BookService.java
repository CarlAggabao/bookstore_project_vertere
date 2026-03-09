package com.carl.onlinebookstore.service;

import com.carl.onlinebookstore.dto.BookResponseDTO;
import com.carl.onlinebookstore.dto.CategoryResponseDTO;
import com.carl.onlinebookstore.entity.Book;
import com.carl.onlinebookstore.entity.Category;
import com.carl.onlinebookstore.repository.BookRepository;
import com.carl.onlinebookstore.repository.CategoryRepository;
import org.jspecify.annotations.NonNull;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Service
public class BookService {
    private final BookRepository bookRepository;
    private final CategoryRepository categoryRepository;

    public BookService(BookRepository bookRepository, CategoryRepository categoryRepository) {
        this.bookRepository = bookRepository;
        this.categoryRepository = categoryRepository;
    }

    public List<BookResponseDTO> getAllBooks(){
        return bookRepository.findAll()
                .stream()
                .map(this::getBookResponseDTO)
                .collect(Collectors.toList());

    }

    public BookResponseDTO getBookById(Long id) {
        Book book = bookRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Book not found with id: " + id));

        return getBookResponseDTO(book);
    }

    public List<CategoryResponseDTO> getAllCategories(){
        return categoryRepository.findAll()
                .stream()
                .map(category -> {
                    CategoryResponseDTO dto = new CategoryResponseDTO();
                    dto.setId(category.getId());
                    dto.setName(category.getName());
                    return dto;
                })
                .collect(Collectors.toList());
    }

//    public List<BookResponseDTO> filterByCategory(Long id){
//        Category category = categoryRepository.findById(id)
//                .orElseThrow(() -> new RuntimeException("Category not found with id: " + id));
//
//        return bookRepository.findAllByCategory(category)
//                .stream()
//                .map(this::getBookResponseDTO) // reuse the same helper!
//                .collect(Collectors.toList());
//    }
//
//    public List<BookResponseDTO> searchBooks(String keyword){
//        return bookRepository.searchBooks(keyword)
//                .stream()
//                .map(this::getBookResponseDTO) // reuse the same helper!
//                .collect(Collectors.toList());
//    }

    public List<BookResponseDTO> searchAndFilter(String keyword, Long categoryId) {
        return bookRepository.searchAndFilter(keyword, categoryId)
                .stream()
                .map(this::getBookResponseDTO)
                .collect(Collectors.toList());
    }

    //Helper Function
    @NonNull
    private BookResponseDTO getBookResponseDTO(Book book) {
        BookResponseDTO dto = new BookResponseDTO();
        dto.setId(book.getId());
        dto.setTitle(book.getTitle());
        dto.setAuthor(book.getAuthor());
        dto.setPrice(book.getPrice());
        dto.setDescription(book.getDescription());

        CategoryResponseDTO categoryDTO = new CategoryResponseDTO();
        categoryDTO.setId(book.getCategory().getId());
        categoryDTO.setName(book.getCategory().getName());
        dto.setCategory(categoryDTO);

        return dto;
    }
}
