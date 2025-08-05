package com.ex4.books.entities;

import jakarta.persistence.*;
import jakarta.validation.constraints.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

/**
 * Entity representing a Book in the catalog.
 * Includes fields for title, author, decription, price, category,
 * image, inventory count, featured status, and reviews.
 */
@Entity
public class Book {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Size(min=3, max=90, message="Title must be between 3 to 90 characters")
    private String title;

    @NotBlank(message="Author is required")
    private String author;

    @NotBlank(message="Description is required")
    @Size(max=2000, message="Description must be less than 1000 characters")
    @Column(length=2000)
    private String description;

    @NotNull(message="Price is required")
    @Min(value=1, message="Price must be equal or greater that 1")
    private BigDecimal price;

    private String imageName;

    @ManyToOne
    @NotNull(message="Category must be selected")
    private Category category;

    @PositiveOrZero(message="Inventory must be positive or zero")
    private int inventory;  // when 0 the book is not shown in search or catalog only in order history

    @OneToMany(mappedBy = "book", cascade = CascadeType.ALL)
    private List<Review> reviews;

    private boolean locked = false;

    private boolean featured;

    private LocalDateTime featuredAt;

    public Book(){}

    /**
     * Constructs a book with required details and default inventory.
     */
    public Book(String title, String author, String description, BigDecimal price, String imageName, Category category) {
        this.title = title;
        this.author = author;
        this.description = description;
        this.price = price;
        this.imageName = imageName;
        this.category = category;
        this.inventory = 100;
    }

    /**
     * @return list of reviews sorted by most recent
     */
    public List<Review> getReviews() {
        if (reviews != null) {
            return reviews.stream().sorted((r1, r2)->r2.getDateTime().compareTo(r1.getDateTime())).collect(Collectors.toList());
        }
        return reviews;
    }

    public void setReviews(List<Review> reviews) {
        this.reviews = reviews;
    }

    public boolean isFeatured() {
        return featured;
    }

    public void setFeatured(boolean featured) {
        this.featured = featured;
    }

    public int getInventory() {
        return inventory;
    }

    public void setInventory(int inventory) {
        this.inventory = inventory;
    }

    /**
     * Decreases inventory by 1 if available.
     * If inventory reaches 0, disables featured flag.
     */
    public void decreaseInventory() {
        if(inventory > 0) {
            this.inventory -= 1;
            if(this.inventory == 0){
                featured = false;
            }
        }else{
            throw new IllegalArgumentException("book is not in the inventory");
        }
    }

    public void increaseInventory() {
        this.inventory += 1;
    }

    public Category getCategory() {
        return category;
    }

    public void setCategory(Category category) {
        this.category = category;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getAuthor() {
        return author;
    }

    public void setAuthor(String author) {
        this.author = author;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public BigDecimal getPrice() {
        return price;
    }

    public void setPrice(BigDecimal price) {
        this.price = price;
    }

    public String getImageName() {
        return imageName;
    }

    public void setImageName(String imageName) {
        this.imageName = imageName;
    }

    public boolean isLocked() {
        return locked;
    }

    public void setLocked(boolean locked) {
        this.locked = locked;
    }

    public LocalDateTime getFeaturedAt() {
        return featuredAt;
    }

    public void setFeaturedAt(LocalDateTime featuredAt) {
        this.featuredAt = featuredAt;
    }

    @Override
    public boolean equals(Object obj){
        if(!(obj instanceof Book)){
            return false;
        }
        return this.id.equals(((Book)obj).id);
    }
    @Override
    public int hashCode() {
        return this.id.hashCode();
    }
}
