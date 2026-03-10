package com.carl.onlinebookstore.repository;


import com.carl.onlinebookstore.entity.Book;
import com.carl.onlinebookstore.entity.Cart;
import com.carl.onlinebookstore.entity.CartItem;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface CartItemRepository extends JpaRepository<CartItem, Long> {
    Optional<CartItem> findByCartAndBook(Cart cart, Book book);
}
