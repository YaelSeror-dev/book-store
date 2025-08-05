package com.ex4.books.entities;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotNull;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * Entity representing a user's cart.
 * Holds cart items, associated user, status, and order date.
 */
@Entity
public class Cart {
    /**
     * Status of the cart: OPEN or CLOSED.
     */
    public enum CartStatus{
        OPEN,
        CLOSED
    }

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne
    @JoinColumn(name = "user_id")
    @NotNull(message = "User must not be null")
    private User user;

    @OneToMany(mappedBy = "cart", cascade=CascadeType.ALL)
    private List<CartItem> cartItems;

    @NotNull(message = "Cart status is required")
    private CartStatus status;

    private LocalDateTime dateTime;

    /**
     * Default constructor initializing the cart with OPEN status,
     * empty item list, and current timestamp.
     */
    public Cart(){
        this.cartItems = new ArrayList<CartItem>();
        this.status = CartStatus.OPEN;
        this.dateTime = LocalDateTime.now();
    }

    /**
     * Constructs a cart for a given user.
     * @param user The user this cart belongs to.
     */
    public Cart(User user){
        this();
        this.user = user;
        this.dateTime = LocalDateTime.now();
    }

    /**
     * Closes the cart and sets order placement time.
     */
    public void placeOrder(){
        this.dateTime = LocalDateTime.now();
        this.status = CartStatus.CLOSED;
    }

    public LocalDateTime getDateTime() {
        return dateTime;
    }

    public void setDateTime(LocalDateTime dateTime) {
        this.dateTime = dateTime;
    }

    public User getUser() {
        return user;
    }

    public void setUser(User user) {
        this.user = user;
    }

    public List<CartItem> getCartItems() {
        return cartItems;
    }

    public void setCartItems(List<CartItem> cartItems) {
        this.cartItems = cartItems;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public CartStatus getStatus() {
        return status;
    }

    public void setStatus(CartStatus status) {
        this.status = status;
    }

    /**
     * Adds a book to the cart. If the book already exists in the cart,
     * increments the quantity by 1.
     * @param book The book to add.
     */
    public void addToCart(Book book) {
        for (CartItem item : cartItems) {
            if (item.getBook().getId().equals(book.getId())) {
                item.setQuantity(item.getQuantity() + 1);
                return;
            }
        }
        this.cartItems.add(new CartItem(this, book));
    }

    /**
     * @return total number of items in the cart.
     */
    public int totalItemCount() {
        int total = 0;
        for (CartItem item : cartItems) {
            total += item.getQuantity();
        }
        return total;
    }

    /**
     * @return total price for all items in the cart.
     */
    public BigDecimal totalPrice() {
        BigDecimal total = BigDecimal.ZERO;

        for (CartItem item : cartItems) {
            BigDecimal price = item.getBook().getPrice();
            int qty = item.getQuantity();
            total = total.add(price.multiply(BigDecimal.valueOf(qty)));
        }
        return total;
    }
}
