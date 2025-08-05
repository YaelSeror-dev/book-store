package com.ex4.books.configurations;

import com.ex4.books.entities.Book;
import com.ex4.books.entities.User;
import com.ex4.books.repositories.BookRepository;
import com.ex4.books.repositories.UserRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.List;

/**
 * Configuration class responsible for initializing an admin user
 * at application startup if it doesn't already exist.
 */
@Configuration
public class AdminInitializer {
    /**
     * Creates a {@link CommandLineRunner} bean that checks if an admin user
     * exists, and if not, inserts a default admin into the database.
     *
     * @param userRepository the {@link UserRepository} used to access the user table
     * @return a CommandLineRunner that creates the admin user if missing
     */
    @Bean
    CommandLineRunner createAdmin ( UserRepository userRepository ) {
        return args -> {
            User user = userRepository.findByEmail("admin@admin.com");
            if(user != null) {
                return;
            }
            user = new User("Admin", "Admin", "admin@admin.com", "123456", "ROLE_ADMIN");
            userRepository.save(user);
        };
    }


}
