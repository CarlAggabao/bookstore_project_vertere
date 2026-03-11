package com.carl.onlinebookstore.repository;

import com.carl.onlinebookstore.entity.Book;
import com.carl.onlinebookstore.entity.Category;
import com.carl.onlinebookstore.enums.BookStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface BookRepository extends JpaRepository<Book, Long> {
      //Category Filtering
//    List<Book> findAllByCategory(Category category);
//
      //Search Filtering
//    @Query("SELECT b FROM Book b WHERE " +
//            "LOWER(b.title) LIKE LOWER(CONCAT('%', :keyword, '%')) OR " +
//            "LOWER(b.author) LIKE LOWER(CONCAT('%', :keyword, '%')) OR " +
//            "LOWER(b.category.name) LIKE LOWER(CONCAT('%', :keyword, '%'))")
//    List<Book> searchBooks(@Param("keyword") String keyword);

    @Query("SELECT b FROM Book b WHERE " +
            "b.status != 'INACTIVE' AND " + // ← add this!
            "(:keyword IS NULL OR LOWER(b.title) LIKE LOWER(CONCAT('%', :keyword, '%')) OR " +
            "LOWER(b.author) LIKE LOWER(CONCAT('%', :keyword, '%')) OR " +
            "LOWER(b.category.name) LIKE LOWER(CONCAT('%', :keyword, '%'))) " +
            "AND (:categoryId IS NULL OR b.category.id = :categoryId)")
    List<Book> searchAndFilter(
            @Param("keyword") String keyword,
            @Param("categoryId") Long categoryId
    );

    Page<Book> findByStatusNot(BookStatus status, Pageable pageable);

    @Query("SELECT b FROM Book b WHERE " +
            "b.status != 'INACTIVE' AND " +
            "(:keyword IS NULL OR LOWER(b.title) LIKE LOWER(CONCAT('%', :keyword, '%')) OR " +
            "LOWER(b.author) LIKE LOWER(CONCAT('%', :keyword, '%')) OR " +
            "LOWER(b.category.name) LIKE LOWER(CONCAT('%', :keyword, '%'))) " +
            "AND (:categoryId IS NULL OR b.category.id = :categoryId)")
    Page<Book> searchAndFilter(
            @Param("keyword") String keyword,
            @Param("categoryId") Long categoryId,
            Pageable pageable
    );

    List<Book> findByStatusNot(BookStatus status);

}
