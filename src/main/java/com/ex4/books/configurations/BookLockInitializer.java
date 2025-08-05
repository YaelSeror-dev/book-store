package com.ex4.books.configurations;

import com.ex4.books.entities.Book;
import com.ex4.books.repositories.BookRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.List;

/**
 * Configuration class responsible for unlocking any books
 * that were previously locked (e.g., due to admin edits)
 * when the application starts.
 */
@Configuration
public class BookLockInitializer {

    /**
     * A {@link CommandLineRunner} bean that runs on application startup.
     * It scans the book repository for any books marked as locked
     * and unlocks them to prevent edit conflicts left over from a previous session.
     *
     * @param bookRepository the repository used to fetch and update books
     * @return a runnable that performs the unlock logic
     */
    @Bean
    CommandLineRunner freeBookLocks (BookRepository bookRepository ) {
        return (args) ->{
            List<Book> lockedBooks = bookRepository.findByLocked(true);
            for (Book book : lockedBooks) {
                book.setLocked(false);
                bookRepository.save(book);
            }
        } ;
    }
}
