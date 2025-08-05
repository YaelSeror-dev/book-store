package com.ex4.books.repositories;

import com.ex4.books.entities.Cart;
import com.ex4.books.entities.User;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;
import java.util.List;

/**
 * Repository interface for accessing and managing {@link Cart} entities.
 * Inherits basic operations from {@link JpaRepository}.
 * Provides custom methods for retriving carts by user and status.
 */
public interface CartRepository extends JpaRepository<Cart, Long> {
    /**
     * Finds a single cart by user and status.
     * Typically used to get the user's active cart.
     *
     * @param user the user who owns the cart
     * @param status the status of the cart (OPEN / CLOSED)
     * @return an Optional containing the cart if found
     */
    Optional<Cart> findByUserAndStatus(User user, Cart.CartStatus status);

    /**
     * Retrieves all carts belonging to a specific user with the given status.
     * Useful for showing order history.
     *
     * @param user the user whose carts to retrieve
     * @param status the status of the carts
     * @return list of matching carts
     */
    List<Cart> findAllByUserAndStatus(User user, Cart.CartStatus status);
}
