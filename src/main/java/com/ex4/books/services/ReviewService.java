package com.ex4.books.services;

import com.ex4.books.entities.Review;
import com.ex4.books.repositories.ReviewRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.sql.SQLIntegrityConstraintViolationException;

/**
 * Service layer responsible for managing user reviews for books,
 * including creation, retrieval, updating, and deletion.
 */
@Service
public class ReviewService {

    @Autowired
    private ReviewRepository reviewRepository;

    /**
     * Adds a new review to the repository.
     * The database enforces a unique constraint for (user_id, book_id),
     * so a user can only review the same book once.
     *
     * @param review the review to add
     * @return the saved review
     * @throws SQLIntegrityConstraintViolationException if a duplicate review is attempted
     */
    public Review addReview(Review review) throws SQLIntegrityConstraintViolationException  {
        return reviewRepository.save(review);
    }

    /**
     * Updates an existing review.
     *
     * @param review the updated review object
     */
    public void updateReview(Review review) {
        reviewRepository.save(review);
    }

    /**
     * Retrieves a review by its ID.
     *
     * @param id the review ID
     * @return the review if found
     * @throws java.util.NoSuchElementException if not found
     */
    public Review getReviewById(Long id) {
        return reviewRepository.findById(id).orElseThrow();
    }

    /**
     * Deletes a review by its ID.
     *
     * @param reviewId the ID of the review to delete
     */
    public void deleteReview(Long reviewId) {
        reviewRepository.deleteById(reviewId);
    }
}
