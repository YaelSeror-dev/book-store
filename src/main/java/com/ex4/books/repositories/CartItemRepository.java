package com.ex4.books.repositories;

import com.ex4.books.entities.CartItem;
import org.springframework.data.jpa.repository.JpaRepository;

/**
 * Repository interface for managing {@link CartItem} entities.
 * Inherits standard operations from {@link JpaRepository}.
 */
public interface CartItemRepository extends JpaRepository<CartItem, Long> {
}
