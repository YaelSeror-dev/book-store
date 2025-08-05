package com.ex4.books.controllers;

import com.ex4.books.entities.Book;
import com.ex4.books.entities.Review;
import com.ex4.books.entities.User;
import com.ex4.books.services.ReviewService;
import jakarta.servlet.http.HttpSession;
import jakarta.validation.Valid;
import org.springframework.security.core.Authentication;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;

import java.sql.SQLIntegrityConstraintViolationException;
import java.util.NoSuchElementException;

/**
 * Controller that handles review-related operations such as adding, updating,
 * and deleting user reviews for books.
 */
@Controller
@RequestMapping("/reviews")
public class ReviewController {

    @Autowired
    private ReviewService reviewService;

    /**
     * Handles the submission of a new review.
     *
     * @param review   the review to be added
     * @param result   result of validation
     * @param model    model for passing attributes to the view
     * @param session  current user session
     * @param auth     authenticated user (if any)
     * @return redirect or view name
     */
    @PostMapping
    public String onAddReview(@ModelAttribute("review") @Valid Review review, BindingResult result, Model model, HttpSession session, Authentication auth){
        if (result.hasErrors()) {
            Book book = review.getBook();

            model.addAttribute("book", book);
            model.addAttribute("reviews", book.getReviews());
            model.addAttribute("loggedIn", auth != null);
            model.addAttribute("currentUserId", auth != null ? ((User)auth.getPrincipal()).getId() : null);
            model.addAttribute("entity", "books");
            model.addAttribute("message", "");
            model.addAttribute("itemId", book.getId());
            return "bookDetails";
        }
        review.setDateTime(java.time.LocalDateTime.now());
        try {
            review = reviewService.addReview(review);
        }catch (SQLIntegrityConstraintViolationException e){
            model.addAttribute("message", "User can have only one review per book");
        }
        return "redirect:/books/view/" + review.getBook().getId();
    }

    /**
     * Handles updating an existing review.
     *
     * @param review   the updated review
     * @param result   result of validation
     * @param model    model for passing attributes to the view
     * @param auth     authenticated user
     * @return redirect or view name
     */
    @PostMapping("/update")
    public String updateReview(@ModelAttribute("review") @Valid Review review, BindingResult result, Model model, Authentication auth) {
        if (result.hasErrors()) {
            Book book = review.getBook();
            model.addAttribute("book", book);
            model.addAttribute("reviews", book.getReviews());
            model.addAttribute("loggedIn", auth != null);
            model.addAttribute("currentUserId", auth != null ? ((User)auth.getPrincipal()).getId() : null);
            model.addAttribute("entity", "books");
            model.addAttribute("message", "");
            model.addAttribute("itemId", book.getId());
            return "bookDetails";
        }
        review.setDateTime(java.time.LocalDateTime.now());
        reviewService.updateReview(review);
        return "redirect:/books/view/" + review.getBook().getId();
    }

    /**
     * Handles deleting a review. Only the author of the review is allowed to delete it.
     *
     * @param id     the ID of the review to delete
     * @param auth   authenticated user
     * @param model  model for adding error messages
     * @return redirect to the relevant book details page
     */
    @PostMapping("/delete/{id}")
    public String deleteReview(@PathVariable Long id, Authentication auth, Model model) {
        if (auth == null) {
            return "redirect:/login";
        }
        String username = auth.getName();
        Long bookId = null;
        try{
            Review review = reviewService.getReviewById(id);
            bookId = review.getBook().getId();
            if (!review.getUser().getUsername().equals(username)) {
                model.addAttribute("message", "Only the review author can delete the review");
                return "redirect:/books/view/" + bookId;
            }
            reviewService.deleteReview(id);
        }catch(NoSuchElementException ex){
            model.addAttribute("message", "review not found");
            if(bookId != null){
                return "redirect:/books/view/" + bookId;
            }
            return "redirect:/books";
        }
        return "redirect:/books/view/" + bookId;
    }
}
