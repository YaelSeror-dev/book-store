package com.ex4.books.controllers;

import com.ex4.books.entities.Book;
import com.ex4.books.entities.Category;
import com.ex4.books.services.CategoryService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;


import java.util.List;
import java.util.NoSuchElementException;

/**
 * Controller for managing book categories in the application.
 * Allows admins to add, update, view, and delete categories.
 */
@Controller
@RequestMapping("/categories")
public class CategoryController {

    @Autowired
    private CategoryService categoryService;

    /**
     * Displays the category management page with a list of categories and an empty form.
     */
    @GetMapping()
    public String showManageCategories(Model model){
        if (!model.containsAttribute("message")) {
            model.addAttribute("message", "");
        }
        model.addAttribute("category", new Category());
        model.addAttribute("categories", categoryService.findAll());
        model.addAttribute("formAction", "/categories/add");
        return "manageCategories";
    }

    /**
     * Loads an existing category into the form for editing.
     *
     * @param id the ID of the category to edit
     */
    @GetMapping("/view/{id}")
    public String getById(@PathVariable Long id, Model model){
        Category category = null;
        try{
            category = categoryService.getCategoryById(id);
            List<Category> categories = categoryService.findAll();
            model.addAttribute("categories", categories);
        }catch(NoSuchElementException ex){
            model.addAttribute("message", "category not found");
            return "manageCategories";
        }

        model.addAttribute("formAction", "/categories/update");
        model.addAttribute("category", category);
        model.addAttribute("message", "");
        return "manageCategories";
    }

    /**
     * Handles the submission of the "Add Category" form.
     * Validates the input and checks for duplicate category names before saving.
     * If a category with the same name (case-insensitive) already exists,
     * an error message is displayed and the form is re-rendered.
     *
     * @param category the submitted Category object
     * @param result binding result for validation errors
     * @param model the UI model to populate for the view
     * @return the name of the view to render
     */
    @PostMapping("/add")
    public String onAddCategory(@ModelAttribute("category") @Valid Category category, BindingResult result, Model model){
        if (result.hasErrors()) {
            List<Category> categories = categoryService.findAll();
            model.addAttribute("categories", categories);
            model.addAttribute("message", "");
            model.addAttribute("formAction", "/categories/add");
            return "manageCategories";
        }
        if (categoryService.existsByName(category.getCategoryName())) {
            model.addAttribute("categories", categoryService.findAll());
            model.addAttribute("message", "Category with this name already exists.");
            model.addAttribute("formAction", "/categories/add");
            return "manageCategories";
        }
        categoryService.add(category);
        return "redirect:/categories";
    }

    /**
     * Handles updating an existing category.
     */
    @PostMapping("/update")
    public String onUpdateCategory(@ModelAttribute("category") @Valid Category category, BindingResult result, Model model){
        if (result.hasErrors()) {
            model.addAttribute("categories", categoryService.findAll());
            model.addAttribute("message", "Please correct the errors below.");
            model.addAttribute("formAction", "/categories/update");
            return "manageCategories";
        }
        categoryService.update(category);
        return "redirect:/categories";
    }

    /**
     * Attempts to delete a category if no books are assigned to it.
     *
     * @param id the ID of the category to delete
     */
    @PostMapping("/delete/{id}")
    public String deleteCategory(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        boolean deleted = categoryService.deleteIfEmpty(id);
        if (deleted) {
            redirectAttributes.addFlashAttribute("message", "Category deleted successfully.");
        } else {
            redirectAttributes.addFlashAttribute("message", "Cannot delete category with books assigned.");
        }
        return "redirect:/categories";
    }
}
