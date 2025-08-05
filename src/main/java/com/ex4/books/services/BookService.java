package com.ex4.books.services;

import com.ex4.books.entities.Book;
import com.ex4.books.entities.Category;
import com.ex4.books.repositories.BookRepository;
import com.ex4.books.repositories.CategoryRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

/**
 * Service layer for managing book-related operations, such as
 * creating, updating, searching, featuring, and deleting books.
 */
@Service
public class BookService {

    @Autowired
    private BookRepository bookRepository;

    @Autowired
    private CategoryRepository categoryRepository;

    /**
     * Adds a new book to the repository.
     * If the book is marked as featured and does not have a featured timestamp,
     * it sets the curent time as featured timestamp.
     *
     * @param book the book to be added
     */
    public void addBook(Book book){
        if (book.isFeatured() && book.getFeaturedAt() == null) {
            book.setFeaturedAt(LocalDateTime.now());
        }
        bookRepository.save(book);
    }

    /**
     * Updates an existing book.
     * If it's being marked as featured without a featured timestamp,
     * it sets one. Also unlocks the book if it was previously locked.
     *
     * @param book the book to update
     * @return the updated book
     */
    public void updateBook(Book book){
        if (book.isFeatured() && book.getFeaturedAt() == null) {
            book.setFeaturedAt(LocalDateTime.now());
        }
        bookRepository.save(book);
    }

    /**
     * Retrieves all books with inventory greater than zero, sorted by title.
     *
     * @return list of available books
     */
    public List<Book> getAllBooks(){
        return bookRepository.findAllByInventoryGreaterThanOrderByTitleAsc(0);
    }

    /**
     * Retrieves a book by its ID.
     *
     * @param id the ID of the book
     * @return the book
     * @throws IllegalArgumentException if the book is not found
     */
    public Book getBookById(long id){
        Optional<Book> optionalBook = bookRepository.findById(id);
        if(optionalBook.isPresent()){
            return optionalBook.get();
        }
        throw new IllegalArgumentException("Book with given id was not found");
    }

    /**
     * Returns a list of up to 6 featured books, ordered by featured date.
     *
     * @return list of featured books
     */
    public List<Book> getFeaturedBooks() {
        return bookRepository.findByFeaturedTrueOrderByFeaturedAtDesc(PageRequest.of(0, 6));
    }

    /**
     * Checks if more books can be marked as featured (maximum 6).
     *
     * @return true if fewer than 6 books are featured
     */
    public boolean canFeatureMoreBooks() {
        return bookRepository.findByFeaturedTrueOrderByFeaturedAtDesc(Pageable.unpaged()).size() < 6;
    }

    /**
     * Checks whether a book is currently featured.
     *
     * @param id the book ID
     * @return true if the book is featured
     */
    public boolean isFeatured(Long id){
        Book book = getBookById(id);
        return book.isFeatured();
    }

    /**
     * Marks a book as deleted by setting its inventory to zero.
     *
     * @param id the ID of the book to delete
     */
    public void deleteBook(Long id){
        Book book = getBookById(id);
        book.setInventory(0);
        bookRepository.save(book);
    }

    /**
     * Searches for books by keyword (title/author),
     * and optionally filters by category.
     *
     * @param keyword    the search keyword
     * @param categoryId optional category ID to filter results
     * @return list of matching books
     */
    public List<Book> searchBooks(String keyword, Long categoryId){
        if (categoryId != null) {
            return bookRepository.findAvailableByCategoryAndKeyword(categoryId, keyword);
        } else {
            return bookRepository.searchAvailableByKeyword(keyword);
        }
    }

    /**
     * Retrieves all books in a specific category with inventory > 0.
     *
     * @param id category ID
     * @return list of available books in the category
     */
    public List<Book> searchByCategory(Long id){
        return bookRepository.findByCategoryIdAndInventoryGreaterThan(id, 0);
    }

    /**
     * Locks a book so that it cannot be edited or featured.
     *
     * @param book the book to lock
     */
    public void lockBook (Book book){
        book.setLocked(true);
        bookRepository.save(book);
    }

    /**
     * Unlocks a previously locked book by ID.
     *
     * @param id the ID of the book to unlock
     */
    public void unlockBook (Long id){
        Book book = getBookById(id);
        book.setLocked(false);
        bookRepository.save(book);
    }

    /**
     * Retrieves all books that are currently out of stock (inventory equals zero).
     *
     * @return list of out-of-stock books
     */
    public List<Book> getOutOfStockBooks() {
        return bookRepository.findByInventoryEqualsOrderByTitleAsc(0);
    }

}
