package com.ex4.books.repositories;

import com.ex4.books.entities.Book;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.data.domain.Pageable;

import java.util.List;

/**
 * Repository interface for accessing {@link Book} entities from the database.
 * Extends {@link JpaRepository} to provide basic operations.
 * Includes custom methods for searching, filltering, and querying books by various criteria.
 */
public interface BookRepository extends JpaRepository<Book, Long> {
    /**
     * Returns all books that are currently available (inventory > 0).
     *
     * @param inventory the minimum inventory to be considered "available"
     * @return list of all available books sorted alphabetically
     */
    List<Book> findAllByInventoryGreaterThanOrderByTitleAsc(int inventory);

    /**
     * Searches for books that are in stock and whose title or author contains the given keyword.
     * Case-insensitive search.
     *
     * @param keyword the keyword to search
     * @return list of matching available books
     */
    @Query("SELECT b FROM Book b WHERE b.inventory > 0 AND " +
            "(LOWER(b.title) LIKE LOWER(CONCAT('%', :keyword, '%')) OR " +
            "LOWER(b.author) LIKE LOWER(CONCAT('%', :keyword, '%')))")
    List<Book> searchAvailableByKeyword(@Param("keyword") String keyword);

    /**
     * Finds books by category ID that are currently in stock (inventory > 0).
     *
     * @param categoryId the category ID
     * @param inventory the minimum inventory (usually 0)
     * @return list of books in the given category with inventory above the threshold
     */
    List<Book> findByCategoryIdAndInventoryGreaterThan(Long categoryId, int inventory);

    /**
     * Searches for available books in a given category whose title or author contains a keyword.
     * Only returns books with inventory > 0.
     *
     * @param categoryId the ID of the category
     * @param keyword keyword to search in title or author
     * @return list of matching available books
     */
    @Query("SELECT b FROM Book b WHERE b.inventory > 0 AND b.category.id = :categoryId AND " +
            "(LOWER(b.title) LIKE LOWER(CONCAT('%', :keyword, '%')) OR LOWER(b.author) LIKE LOWER(CONCAT('%', :keyword, '%')))")
    List<Book> findAvailableByCategoryAndKeyword(@Param("categoryId") Long categoryId, @Param("keyword") String keyword);

    /**
     * Finds featured books ordered by the date they were marked as featured, descending.
     * Useful for displaying recent featured books on the homepage.
     *
     * @param pageable pagination object to limit results
     * @return list of featured books
     */
    List<Book> findByFeaturedTrueOrderByFeaturedAtDesc(Pageable pageable);

    /**
     * finds all books by their locked state
     * @param locked depicts a book locked for edit
     * @return list of books with given locked state
     */
    List<Book> findByLocked(boolean locked);

    /**
     * Finds all books where the inventory is zero.
     *
     * @param inventory the inventory level to match (should be 0)
     * @return list of books with zero inventory
     */
    List<Book> findByInventoryEqualsOrderByTitleAsc(int inventory);
}
