package com.ex4.books.services;

import com.ex4.books.entities.Category;
import com.ex4.books.repositories.CategoryRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

/**
 * Service layer responsible for managing book categories,
 * including creation, retrieval, updating, and conditional deletion.
 */
@Service
public class CategoryService {

    @Autowired
    private CategoryRepository categoryRepository;

    /**
     * Adds a new category to the repository.
     *
     * @param category the category to add
     * @return the saved category
     */
    public Category add(Category category) {
        return categoryRepository.save(category);
    }

    /**
     * Updates an existing category.
     *
     * @param category the category with updated fields
     * @return the saved category
     */
    public Category update(Category category) {
        return categoryRepository.save(category);
    }

    /**
     * Checks whether a category with the given name (case-insensitive) already exists.
     *
     * @param name the category name to check
     * @return true if a category with the name exists, false otherwise
     */
    public boolean existsByName(String name) {
        return categoryRepository.findByCategoryNameIgnoreCase(name) != null;
    }

    /**
     * Retrieves a category by its ID.
     *
     * @param id the category ID
     * @return the category if found
     * @throws java.util.NoSuchElementException if the category does not exist
     */
    public Category getCategoryById(Long id){
        Optional<Category> category = categoryRepository.findById(id);
        return category.orElseThrow();
    }

    /**
     * Retrieves all categories from the repository.
     *
     * @return list of all categories
     */
    public List<Category> findAll() {
        return categoryRepository.findAll();
    }

    /**
     * Deletes the category if it contains no books.
     *
     * @param categoryId the ID of the category to check and delete
     * @return true if the category was deleted, false otherwise
     */
    public boolean deleteIfEmpty(Long categoryId) {
        Optional<Category> optional = categoryRepository.findById(categoryId);
        if (optional.isPresent()) {
            Category category = optional.get();
            if (category.getBooks() == null || category.getBooks().isEmpty()) {
                categoryRepository.delete(category);
                return true;
            }
        }
        return false;
    }
}
