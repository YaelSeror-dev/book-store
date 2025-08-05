package com.ex4.books.controllers;

import com.ex4.books.entities.User;
import com.ex4.books.services.UserService;
import jakarta.servlet.http.HttpSession;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

/**
 * Controller that handles user-related operations such as registration,
 * login, and logout.
 */
@Controller
@RequestMapping("/users")
public class UserController {

    @Autowired
    private UserService userService;

    /**
     * Displays the login page.
     *
     * @param model the model to populate view data
     * @param successMessage optional flash message from successful registration
     * @return the login view
     */
    @GetMapping("/login")
    public String getLogin(Model model, @ModelAttribute("registrationSuccess") String successMessage) {
        model.addAttribute("message", successMessage != null ? successMessage : "");
        return "login";
    }

    /**
     * Logs the user out and redirects to the login page.
     *
     * @param model model to carry the empty message
     * @param session HTTP session to invalidate
     * @return login view
     */
    @GetMapping("/logout")
    public String getLogout( Model model, HttpSession session){
        model.addAttribute("message", "");
        session.removeAttribute("user");
        return "login";
    }

    /**
     * Processes a login request.
     *
     * @param email user email
     * @param password user password
     * @param model model to hold any login error
     * @param session HTTP session to store the logged-in user
     * @return redirect to home page if successful, otherwise login view
     */
    @PostMapping("/login")
    public String onLogin(@RequestParam String email, @RequestParam String password, Model model, HttpSession session){
        User user = userService.login(email, password);
        if(user == null){
            model.addAttribute("message", "Wrong email or password");
            return "login";
        }else{
            session.setAttribute("user", user);
            return "redirect:/";
        }
    }

    /**
     * Displays the registration page.
     *
     * @param model model to populate with an empty user
     * @return the register view
     */
    @GetMapping("/register")
    public String getRegister(Model model){
        User user = new User();
        model.addAttribute("user", user);
        model.addAttribute("message", "");
        return "register";
    }

    /**
     * Handles the user registration form submission.
     *
     * @param user the user data submitted from the form
     * @param result validation result
     * @param verifyPassword confirmation password field
     * @param model model to display error messages if needed
     * @param redirectAttributes for sending a success message
     * @param session HTTP session
     * @return redirect to login on success, or back to register on error
     */
    @PostMapping("/register")
    public String onRegister(@ModelAttribute("user") @Valid User user, BindingResult result, @RequestParam String verifyPassword, Model model, RedirectAttributes redirectAttributes, HttpSession session){
        if(!user.getPassword().equals(verifyPassword)){
            result.rejectValue("password", "error.user", "Passwords do not match! Please try again");
        }

        if(result.hasErrors()){
            return "register";
        }

        try {
            User createdUser = userService.register(user);
            session.setAttribute("user", createdUser);
            session.setAttribute("registerSuccess", true);
            return "redirect:/users/login";
        } catch (IllegalArgumentException e) {
            model.addAttribute("message", e.getMessage());
            return "register";
        }
    }
}
