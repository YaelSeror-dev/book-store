package com.ex4.books.controllers;

import com.ex4.books.entities.Book;
import com.ex4.books.entities.Review;
import com.ex4.books.entities.User;
import com.ex4.books.services.BookService;
import com.ex4.books.services.CategoryService;
import jakarta.servlet.http.HttpSession;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.*;

/**
 * Controller for managing book-related operations such as viewing, adding,
 * editing, searching, and deleting books. Handles user reviews and session-based
 * recent view tracking.
 */
@Controller
@RequestMapping("/books")
public class BookController {
    public static final String ATTR_VIEW_LIST = "viewList";
    public static final String BOOKS = "books";

    @Autowired
    private BookService bookService;

    @Autowired
    private CategoryService categoryService;

    /**
     * Displays the full catalog of available books.
     */
    @GetMapping
    public String getAllBooks(Model model){
        List<Book> books = bookService.getAllBooks();
        model.addAttribute(BOOKS, books);
        model.addAttribute("categories", categoryService.findAll());
        return "catalog";
    }

    /**
     * Displays details of a specific book and its associated reviews.
     */
    @GetMapping("/view/{id}")
    public String getById(@PathVariable long id, Model model, HttpSession session, Authentication auth){
        Book book = bookService.getBookById(id);

        // Maintain a recent view list
        List<Book> viewList = (List<Book>) session.getAttribute(ATTR_VIEW_LIST);
        viewList.remove(book);
        viewList.add(0, book);
        int MAX_RECENT = 5;
        if (viewList.size() > MAX_RECENT) {
            viewList = viewList.subList(0, MAX_RECENT);
            session.setAttribute(ATTR_VIEW_LIST, new ArrayList<>(viewList)); // reassign trimmed list
        }
        session.setAttribute(ATTR_VIEW_LIST, viewList);

        model.addAttribute("loggedIn", auth != null);

        if (auth != null){
            UserDetails userDetails = (UserDetails)auth.getPrincipal();
            User user = (User)userDetails;
            Optional<Review> existingReview = book.getReviews().stream()
                    .filter(r -> r.getUser().equals(user))
                    .findFirst();

            Review review = existingReview.orElse(new Review(user, book));
            model.addAttribute("currentUserId", user.getId());
            model.addAttribute("review", review);
            if(review.getId() == null){
                model.addAttribute("formAction", "/reviews");
            }else{
                model.addAttribute("formAction", "/reviews/update");
            }
        }else {
            model.addAttribute("review", new Review()); // avoid null reference
        }

        model.addAttribute("book", book);
        model.addAttribute("reviews", book.getReviews());
        model.addAttribute("entity", "books");
        model.addAttribute("itemId", book.getId());

        return "bookDetails";
    }

    /**
     * Displays the form to add a new book.
     */
    @GetMapping("/add")
    public String showAddBook(Model model, HttpSession session){
        Book book = new Book();
        model.addAttribute("book", book);
        model.addAttribute("categories", categoryService.findAll());
        model.addAttribute("message", "");
        model.addAttribute("canFeatureMore", bookService.canFeatureMoreBooks());
        model.addAttribute("formAction", "/books/add");
        return "addBook";
    }

    /**
     * Handles submission of a new book.
     */
    @PostMapping("/add")
    public String onAddBook(@ModelAttribute("book") @Valid Book book, BindingResult result, @RequestParam("image") MultipartFile image, Model model){
        if(result.hasErrors()){
            model.addAttribute("canFeatureMore", bookService.canFeatureMoreBooks());
            model.addAttribute("categories", categoryService.findAll());
            model.addAttribute("message", "");
            model.addAttribute("formAction", "/books/add");
            return "addBook";
        }

        if (book.isFeatured() && !bookService.canFeatureMoreBooks()) {
            model.addAttribute("message", "Cannot feature more than 6 books.");
            model.addAttribute("categories", categoryService.findAll());
            return "addBook";
        }

        if(image != null && !image.isEmpty()){
            String fileName = UUID.randomUUID().toString() + "_" + image.getOriginalFilename();
            Path imageUploadFolder = Paths.get("image_uploads");
            try {
                Files.createDirectories(imageUploadFolder);
                image.transferTo(imageUploadFolder.resolve(fileName));
                book.setImageName(fileName);
            }catch(IOException e){
                model.addAttribute("message","unable to upload image");
                return "addBook";
            }
        }
        bookService.addBook(book);
        return "redirect:/books";
    }

    /**
     * Displays the form to edit an existing book.
     */
    @GetMapping("/edit/{id}")
    public String showEditBook(@PathVariable long id, Model model, RedirectAttributes redirectAttributes, HttpSession session){
        try{
            Book book = bookService.getBookById(id);
            if(book.isLocked()){
                redirectAttributes.addFlashAttribute("message", "This book is currently being edited by another admin");
                return "redirect:/books/view/"+ book.getId();
            }else{
                model.addAttribute("message", "");
                bookService.lockBook(book);
            }
            model.addAttribute("book", book);
            model.addAttribute("categories", categoryService.findAll());
            model.addAttribute("canFeatureMore", bookService.canFeatureMoreBooks());
            model.addAttribute("formAction", "/books/edit");
            session.setAttribute("editBook", book.getId());
            return "addBook";
        }catch(IllegalArgumentException e){
            List<Book> books = bookService.getAllBooks();
            model.addAttribute(BOOKS, books);
            model.addAttribute("message", "book was not found");
            model.addAttribute("categories", categoryService.findAll());
            return "catalog";
        }
    }

    /**
     * Handles submission of a book update.
     */
    @PostMapping("/edit")
    public String onEditBook(@ModelAttribute("book") @Valid Book book, BindingResult result, @RequestParam("image") MultipartFile image, @RequestParam(name="keepImage", required = false) String keepImage, Model model, HttpSession session){
        if (result.hasErrors()) {
            model.addAttribute("categories", categoryService.findAll());
            model.addAttribute("message", "");
            model.addAttribute("canFeatureMore", bookService.canFeatureMoreBooks());
            model.addAttribute("formAction", "/books/edit");
            return "addBook";
        }

        if (!bookService.isFeatured(book.getId()) && book.isFeatured() && !bookService.canFeatureMoreBooks()) {
            model.addAttribute("message", "Cannot feature more than 6 books.");
            model.addAttribute("categories", categoryService.findAll());
            return "addBook";
        }

        if(image != null && !image.isEmpty()){
            String fileName = UUID.randomUUID().toString() + "_" + image.getOriginalFilename();
            Path imageUploadFolder = Paths.get("image_uploads");
            try {
                Files.createDirectories(imageUploadFolder);
                image.transferTo(imageUploadFolder.resolve(fileName));
                if(book.getImageName() != null){
                    Files.deleteIfExists(imageUploadFolder.resolve(book.getImageName()));
                }

                book.setImageName(fileName);

            }catch(IOException e){
                model.addAttribute("message","unable to upload image");
                return "addBook";
            }
        }else if(keepImage != null && keepImage.equals("remove")){
            book.setImageName(null);
        }
        bookService.updateBook(book);

        // Update session view list
        List<Book> viewList = (List<Book>) session.getAttribute(ATTR_VIEW_LIST);
        int index  = viewList.indexOf(book);
        if(index > -1){
            viewList.set(index, book);
        }
        session.removeAttribute("editBook");
        bookService.unlockBook(book.getId());
        return "redirect:/books";
    }

    /**
     * Handles searching books by keyword and optionally by category.
     */
    @PostMapping("/search")
    public String searchBooks(@RequestParam String keyword, @RequestParam(required = false) Long categoryId, Model model){
        List<Book> books = bookService.searchBooks(keyword, categoryId);
        model.addAttribute(BOOKS, books);
        model.addAttribute("categories", categoryService.findAll());
        model.addAttribute("selectedCategoryId", categoryId);
        model.addAttribute("keyword", keyword);
        return "catalog";
    }

    /**
     * Handles searching books by category only.
     */
    @PostMapping("/category")
    public String searchByCategory(@RequestParam Long categoryId, Model model){
        List<Book> books = bookService.searchByCategory(categoryId);
        model.addAttribute(BOOKS, books);
        return "catalog";
    }

    /**
     * Displays a list of books that are currently out of stock (inventory == 0).
     * This route is accessible only to admin users.
     *
     * @param model the model used to pass data to the view
     * @return the catalog view showing only out-of-stock books
     */
    @GetMapping("/outofstock")
    public String getOutOfStockBooks(Model model) {
        List<Book> books = bookService.getOutOfStockBooks();
        model.addAttribute(BOOKS, books);
        model.addAttribute("categories", categoryService.findAll());
        model.addAttribute("message", "These books are currently out of stock.");
        return "catalog";
    }

    /**
     * Soft deletes a book by setting its inventory to zero.
     */
    @PostMapping("/delete/{id}")
    public String deleteBook(@PathVariable Long id){
        bookService.deleteBook(id);
        return "redirect:/books";
    }

    /**
     * Exception handler for when a book is not found.
     */
    @ExceptionHandler
    public String handleBookNotFound(IllegalArgumentException ex, Model model){
        model.addAttribute("message", ex.getMessage());
        List<Book> books = bookService.getAllBooks();
        model.addAttribute(BOOKS, books);
        model.addAttribute("categories", categoryService.findAll());
        return "catalog";
    }
}
