package com.ex4.books.repositories;

import com.ex4.books.entities.Category;
import org.springframework.data.jpa.repository.JpaRepository;

/**
 * Repository interface for managing {@link Category} entities.
 * Provides basic operations through {@link JpaRepository}.
 * Provides custom methods for retrieving carts by name.
 */
public interface CategoryRepository extends JpaRepository<Category, Long> {
    /**
     * Find category by name, not case sensitivity.
     *
     * @param categoryName the name of the catgory to search for
     * @return the Category if found, or null if not found
     */
    Category findByCategoryNameIgnoreCase(String categoryName);
}
