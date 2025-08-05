package com.ex4.books.services;

import java.util.List;
import com.ex4.books.entities.Book;
import com.ex4.books.entities.Cart;
import com.ex4.books.entities.CartItem;
import com.ex4.books.entities.User;
import com.ex4.books.repositories.BookRepository;
import com.ex4.books.repositories.CartItemRepository;
import com.ex4.books.repositories.CartRepository;
//import com.ex4.books.services.BookService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.NoSuchElementException;
import java.util.Optional;
import java.util.stream.Collectors;


/**
 * Service layer responsible for managing shopping cart operations,
 * such as adding/removing books, updating item quantities,
 * retrieving cart history, and placing orders.
 */
@Service
public class CartService {

    @Autowired
    private CartRepository cartRepository;

    @Autowired
    private CartItemRepository cartItemRepository;

    @Autowired
    private BookService bookService;

    /**
     * Adds a book to the user's open cart.
     * Also decreases the book's inventory immediately to reserve it.
     *
     * @param bookId the ID of the book to add
     * @param user   the user whose cart is being updated
     * @throws NoSuchElementException if the book is not found
     */
    @Transactional
    public void addBookToCart(Long bookId, User user) {
        Book book = bookService.getBookById(bookId);
        if (book == null) {
            throw new NoSuchElementException("Book not found");
        }
        book.decreaseInventory();
        bookService.updateBook(book);
        Cart cart = getOpenCart(user);
        if(cart == null){
            cart = new Cart(user);
        }
        cart.addToCart(book);
        cartRepository.save(cart);
    }

    /**
     * Removes an item from the user's open cart and restores the inventory.
     *
     * @param itemId the ID of the cart item to remove
     * @param user   the user whose cart is being modified
     * @throws IllegalArgumentException if the item is not found in the cart
     */
    @Transactional
    public void removeCartItem(Long itemId, User user) {
        Cart cart = getOpenCart(user);
        if (cart != null && cart.getCartItems() != null) {
            Optional<CartItem> opt = cart.getCartItems().stream().filter(i -> i.getId().equals(itemId)).findFirst();
            if(opt.isEmpty()){
                throw new IllegalArgumentException();
            }
            Book book = opt.get().getBook();
            book.setInventory(opt.get().getQuantity()+book.getInventory());
            cart.getCartItems().removeIf(item -> item.getId().equals(itemId));
            bookService.updateBook(book);
            cartItemRepository.deleteById(itemId);
            cartRepository.save(cart);
        }
    }

    /**
     * Retrieves the user's currently open cart.
     *
     * @param user the user
     * @return the open cart, or null if none exists
     */
    public Cart getOpenCart(User user){
        Optional<Cart> cart = cartRepository.findByUserAndStatus(user,Cart.CartStatus.OPEN);
        if(cart.isPresent()){
            return cart.get();
        }
        return null;
    }

    /**
     * Retrieves the user's order history (closed carts), sorted by most recent first.
     *
     * @param user the user
     * @return list of previously ordered carts
     */
    public List<Cart> getCartHistory(User user){
        List<Cart> cartList = cartRepository.findAllByUserAndStatus(user, Cart.CartStatus.CLOSED);
        if (cartList != null) {
            return cartList.stream().sorted((c1, c2)->c2.getDateTime().compareTo(c1.getDateTime())).collect(Collectors.toList());
        }
        return cartList;
    }

    /**
     * Updates the quantity of a cart item, and adjusts inventory accordingly.
     * If increasing quantity, reserves more inventory (if available).
     * If decreasing quantity, releases the difference back to inventory.
     *
     * @param itemId   the ID of the cart item
     * @param quantity the new quantity
     * @param user     the user who owns the cart
     * @throws IllegalArgumentException if quantity exceeds available inventory
     */
    @Transactional
    public void updateItemQuantity(Long itemId, int quantity, User user) {
        Cart cart = getOpenCart(user);
        if (cart == null) return;

        for (CartItem item : cart.getCartItems()) {
            if (item.getId().equals(itemId)) {
                Book book = item.getBook();
                int currentQuantity = item.getQuantity();
                int difference = quantity - currentQuantity;

                if (difference > 0) {
                    if (difference > book.getInventory()) {
                        throw new IllegalArgumentException("Not enough inventory available");
                    }
                    book.setInventory(book.getInventory() - difference);
                } else if (difference < 0) {
                    book.setInventory(book.getInventory() + Math.abs(difference));
                }
                item.setQuantity(quantity);
                cartItemRepository.save(item);
                cartRepository.save(cart);
                return;
            }
        }
    }

    /**
     * Finalizes the cart and marks it as ordered (CLOSED).
     * No additional inventory adjustments are made here,
     * as inventory has already been reserved during cart updates.
     *
     * @param user the user placing the order
     * @return the finalized cart
     */
    public Cart orderCart(User user){
        Cart cart = getOpenCart(user);
        if(cart != null){
            cart.placeOrder();
            cartRepository.save(cart);
        }
        return cart;
    }
}
