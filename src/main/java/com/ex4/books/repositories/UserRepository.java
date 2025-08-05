package com.ex4.books.repositories;

import com.ex4.books.entities.User;
import org.springframework.data.jpa.repository.JpaRepository;

/**
 * Repository interface for managing {@link User} entities.
 * Provides standard operations via {@link JpaRepository},
 * and includes custom methods for looking up users by email and pasword.
 */
public interface UserRepository extends JpaRepository<User, Long> {
    /**
     * Finds a user by their email and password.
     *
     * @param email the user's email address
     * @param password the user's raw (unencrypted) password
     * @return the matching user, or null if not found
     */
    public User findByEmailAndPassword(String email, String password);

    /**
     * Finds a user by their email.
     *
     * @param email the user's email address
     * @return the matching user, or null if not found
     */
    public User findByEmail(String email);
}
