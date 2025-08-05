package com.ex4.books.controllers;

import com.ex4.books.entities.User;
import com.ex4.books.services.BookService;
import jakarta.servlet.http.HttpSession;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;

/**
 * Controller responsible for handling requests to the home (index) page.
 */
@Controller
@RequestMapping("/")
public class IndexController {

    @Autowired
    private BookService bookService;

    /**
     * Displays the index page with a list of featured books.
     * If the user is logged in, adds their full name to the model for greeting.
     *
     * @param model   Spring's model to hold view data
     * @param session current HTTP session
     * @return the name of the view to render (index.html)
     */
    @GetMapping
    public String getIndex(Model model, HttpSession session) {
        // If user is logged in, show greeting
        if (session.getAttribute("user") != null) {
            User user = (User) session.getAttribute("user");
            model.addAttribute("greeting", user.fullName());
        }
        // Add featured books to the model
        model.addAttribute("featuredBooks", bookService.getFeaturedBooks());
        return "index";
    }
}
