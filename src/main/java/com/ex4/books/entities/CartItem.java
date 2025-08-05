package com.ex4.books.entities;

import jakarta.persistence.*;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;

/**
 * Represents an individual item in a shopping cart.
 * Each item links to a specific book and tracks quantity ordered.
 */
@Entity
public class CartItem {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Min(value=1, message="Quantity must be at least 1")
    private int quantity;

    @ManyToOne
    @JoinColumn(name="cart_id")
    @NotNull(message = "Cart must not be null")
    private Cart cart;

    @ManyToOne
    @JoinColumn(name="book_id")
    @NotNull(message = "Book must not be null")
    private Book book;

    /**
     * Constructs a new CartItem for the given cart and book,
     * initializing the quantity to 1.
     *
     * @param cart the associated cart
     * @param book the book being added
     */
    public CartItem( Cart cart, Book book) {
        this.cart = cart;
        this.book = book;
        this.quantity = 1;
    }

    public CartItem() {}

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Cart getCart() {
        return cart;
    }

    public void setCart(Cart cart) {
        this.cart = cart;
    }

    public Book getBook() {
        return book;
    }

    public void setBook(Book book) {
        this.book = book;
    }

    public int getQuantity() {
        return quantity;
    }

    public void setQuantity(int quantity) {
        this.quantity = quantity;
    }
}
