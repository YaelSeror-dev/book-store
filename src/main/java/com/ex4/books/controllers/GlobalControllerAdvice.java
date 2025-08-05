package com.ex4.books.controllers;

import com.ex4.books.entities.Book;
import com.ex4.books.entities.Cart;
import com.ex4.books.entities.User;
import com.ex4.books.services.CartService;
import jakarta.servlet.http.HttpSession;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.Authentication;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.ModelAttribute;

import java.util.ArrayList;

/**
 * Global controller advice that injects commonly used model attributes and handles exceptions.
 */
@ControllerAdvice
public class GlobalControllerAdvice {

    @Autowired
    private CartService cartService;

    /**
     * Ensures a recent-viewed book list exists in the session and adds it to the model.
     *
     * @param model   Spring model to update
     * @param session current HTTP session
     */
    @ModelAttribute
    public void addViewList(Model model, HttpSession session) {
        if (session.getAttribute(BookController.ATTR_VIEW_LIST) == null) {
            session.setAttribute(BookController.ATTR_VIEW_LIST, new ArrayList<Book>());
        }
        model.addAttribute(BookController.ATTR_VIEW_LIST, session.getAttribute(BookController.ATTR_VIEW_LIST));
    }

    /**
     * Adds the currently authenticated user to the model for global access in views.
     *
     * @param model          Spring model to update
     * @param authentication current authentication object
     */
    @ModelAttribute("currentUser")
    public void addCurrentUser(Model model, Authentication authentication) {
        if (authentication != null && authentication.getPrincipal() instanceof com.ex4.books.entities.User user) {
            model.addAttribute("currentUser", user);
        }
    }

    /**
     * Adds the current number of items in the user's cart to the model.
     *
     * @param session current HTTP session
     * @return total number of items in the user's open cart
     */
    @ModelAttribute("cartItemCount")
    public int addCartItemCount(HttpSession session) {
        Object principal = session.getAttribute("user");  // Optional fallback if user not in session
        User user = principal instanceof User u ? u : null;

        if (user == null) return 0;

        Cart cart = cartService.getOpenCart(user);
        return cart != null ? cart.totalItemCount() : 0;
    }

    /**
     * Global exception handler for any uncaught exceptions in controllers.
     *
     * @param e     the exception that occurred
     * @param model Spring model to pass the error message
     * @return the name of the error view
     */
    @ExceptionHandler(Exception.class)
    public String exceptionHandler( Exception e, Model model) {
        model.addAttribute("message", e.getMessage());
        return "error";
    }
}
