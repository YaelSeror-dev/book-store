package com.ex4.books.repositories;

import com.ex4.books.entities.Review;
import org.springframework.data.jpa.repository.JpaRepository;

/**
 * Repository interface for managing {@link Review} entities.
 * Inherits standard operations from {@link JpaRepository}.=
 */
public interface ReviewRepository extends JpaRepository<Review, Long> {
}
