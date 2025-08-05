package com.ex4.books.controllers;

import com.ex4.books.entities.Book;
import com.ex4.books.entities.Cart;
import com.ex4.books.entities.User;
import com.ex4.books.services.CartService;
import jakarta.servlet.http.HttpSession;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.List;
import java.util.NoSuchElementException;

/**
 * Controller responsible for managing shopping cart functionality:
 * viewing, adding, updating, removing items, placing orders, and showing order history.
 */
@Controller
@RequestMapping("/carts")
public class CartController {

    @Autowired
    private CartService cartService;

    /**
     * Displays the current open cart for the logged-in user.
     */
    @GetMapping
    public String getOpenCart(Model model, HttpSession session) {
        User user = (User) session.getAttribute("user"); // ✅ assume user exists
        Cart cart = cartService.getOpenCart(user);
        model.addAttribute("cart", cart);
        return "cart";
    }

    /**
     * Adds a book to the user's cart.
     */
    @PostMapping("/addbook")
    public String addBookToCart(@RequestParam("bookId") Long bookId, Model model, HttpSession session) {
        User user = (User) session.getAttribute("user");
        Cart cart = null;
        if(user == null){
            return "login";
        }
        try{
            cartService.addBookToCart(bookId, user);
            cart  =  cartService.getOpenCart(user);
        }catch(NoSuchElementException ex){
            model.addAttribute("message", "could not find book");
        }catch(IllegalArgumentException ex){
            model.addAttribute("message", "Book is out of supply");
        }
        session.setAttribute("cart", cart);
        return "redirect:/books";
    }

    /**
     * Updates the quantity of a specific cart item.
     */
    @PostMapping("/updatequantity")
    public String updateQuantity(@RequestParam Long itemId, @RequestParam int quantity, RedirectAttributes redirectAttributes, Authentication auth) {
        UserDetails userDetails = (UserDetails)auth.getPrincipal();
        User user = (User)userDetails;
        try {
            if(quantity > 0){
                cartService.updateItemQuantity(itemId, quantity, user);
                redirectAttributes.addFlashAttribute("message", "Quantity updated successfully");
            }else{
                redirectAttributes.addFlashAttribute("message", "Quantity must be at least 1");
            }
        }catch(IllegalArgumentException ex){
            redirectAttributes.addFlashAttribute("message", ex.getMessage());
        }
        return "redirect:/carts";
    }

    /**
     * Removes an item from the cart.
     */
    @PostMapping("/removeitem")
    public String removeItem(@RequestParam("itemId") Long itemId, HttpSession session, Model model) {
        User user = (User) session.getAttribute("user");
        if (user == null) {
            model.addAttribute("message", "Please log in to update your cart.");
            return "redirect:/users/login";
        }

        cartService.removeCartItem(itemId, user);
        Cart cart  =  cartService.getOpenCart(user);
        session.setAttribute("cart", cart);
        return "redirect:/carts";
    }

    /**
     * Places the current cart as an order.
     */
    @PostMapping("/order")
    public String orderCart(Model model, HttpSession session, Authentication auth) {
        UserDetails userDetails = (UserDetails)auth.getPrincipal();
        User user = (User)userDetails;
        Cart cart = cartService.orderCart(user);
        if(cart != null){
            model.addAttribute("message", "Your order has been placed successfully !");
        }
        return "cart";
    }

    /**
     * Displays the order history of the current user.
     */
    @GetMapping("/history")
    public String getHistory(Model model, Authentication auth) {
        UserDetails userDetails = (UserDetails)auth.getPrincipal();
        User user = (User)userDetails;
        List<Cart> cartList = cartService.getCartHistory(user);
        model.addAttribute("cartHistory", cartList);
        return "history";
    }
}
