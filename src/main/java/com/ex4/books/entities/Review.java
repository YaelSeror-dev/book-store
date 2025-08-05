package com.ex4.books.entities;

import jakarta.persistence.*;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.time.LocalDateTime;

/**
 * Represents a review that a user leaves for a book.
 * Each user can leave only one review per book (enforced by a unique constraint).
 */
@Entity
@Table(uniqueConstraints = @UniqueConstraint(columnNames = {"user_id", "book_id"}))
public class Review {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotNull(message = "User is required")
    @ManyToOne
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    @NotNull(message = "Book is required")
    @ManyToOne
    @JoinColumn(name = "book_id", nullable = false)
    private Book book;

    @Column(length = 1000)
    @Size(max = 1000, message = "Review must be less than 1000 characters")
    private String content;

    @NotNull(message = "Rating is required")
    @Min(value = 1, message = "Rating must be at least 1 star")
    @Max(value = 5, message = "Rating cannot be more than 5 stars")
    private Integer rating;

    private LocalDateTime dateTime;

    public Review() {}

    /**
     * Constructor to create a new review with a user and book.
     * Sets the creation time to now.
     *
     * @param user the user writing the review
     * @param book the book being reviewed
     */
    public Review(User user, Book book) {
        this.dateTime = LocalDateTime.now();
        this.user = user;
        this.book = book;
    }

    /**
     * Constructor to create a new review with a user, book, and rating.
     *
     * @param user the user writing the review
     * @param book the book being reviewed
     * @param rating the star rating given (1–5)
     */
    public Review(User user, Book book, Integer rating) {
        this(user, book);
        this.rating = rating;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getContent() {
        return content;
    }

    public void setContent(String content) {
        this.content = content;
    }

    public Book getBook() {
        return book;
    }

    public void setBook(Book book) {
        this.book = book;
    }

    public User getUser() {
        return user;
    }

    public void setUser(User user) {
        this.user = user;
    }

    public LocalDateTime getDateTime() {
        return dateTime;
    }

    public void setDateTime(LocalDateTime dateTime) {
        this.dateTime = dateTime;
    }

    public Integer getRating() {
        return rating;
    }

    public void setRating(Integer rating) {
        this.rating = rating;
    }

    /**
     * Sets the creation date before persisting if not already set.
     */
    @PrePersist
    public void onCreate() {
        if (this.dateTime == null) {
            this.dateTime = LocalDateTime.now();
        }
    }
}
