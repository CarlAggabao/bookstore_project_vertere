package com.carl.onlinebookstore.service;

import com.carl.onlinebookstore.dto.BookResponseDTO;
import com.carl.onlinebookstore.dto.CategoryResponseDTO;
import com.carl.onlinebookstore.entity.Book;
import com.carl.onlinebookstore.entity.Category;
import com.carl.onlinebookstore.enums.BookStatus;
import com.carl.onlinebookstore.repository.BookRepository;
import com.carl.onlinebookstore.repository.CategoryRepository;
import org.jspecify.annotations.NonNull;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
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

//    public List<BookResponseDTO> getAllBooks(){
//        return bookRepository.findAll()
//                .stream()
//                .filter(book -> book.getStatus() != BookStatus.INACTIVE)
//                .map(this::getBookResponseDTO)
//                .collect(Collectors.toList());
//
//    }

    public Page<BookResponseDTO> getAllBooks(int page, int size) {
        Pageable pageable = PageRequest.of(page, size);
        return bookRepository.findByStatusNot(BookStatus.INACTIVE, pageable)
                .map(this::getBookResponseDTO);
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

//    public List<BookResponseDTO> searchAndFilter(String keyword, Long categoryId) {
//        return bookRepository.searchAndFilter(keyword, categoryId)
//                .stream()
//                .map(this::getBookResponseDTO)
//                .collect(Collectors.toList());
//    }

    public Page<BookResponseDTO> searchAndFilter(
            String keyword, Long categoryId, int page, int size) {
        Pageable pageable = PageRequest.of(page, size);
        return bookRepository.searchAndFilter(keyword, categoryId, pageable)
                .map(this::getBookResponseDTO);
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
        dto.setStatus(book.getStatus());
        dto.setQuantity(book.getQuantity());

        CategoryResponseDTO categoryDTO = new CategoryResponseDTO();
        categoryDTO.setId(book.getCategory().getId());
        categoryDTO.setName(book.getCategory().getName());
        dto.setCategory(categoryDTO);

        return dto;
    }
}
