package com.ex4.books.services;

import com.ex4.books.entities.User;
import com.ex4.books.repositories.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

/**
 * Service responsible for user registration, login, and authentication logic.
 * Implements Spring Security's {@link UserDetailsService}
 * for intagration with authentication.
 */
@Service
public class UserService implements UserDetailsService {

    @Autowired
    private UserRepository userRepository;

    /**
     * Registers a new user.
     * Set the default role to "ROLE_USER".
     *
     * @param user the user to register
     * @return the saved user
     * @throws IllegalArgumentException if a user with the same email already exists
     */
    public User register(User user){
        if (userRepository.findByEmail(user.getEmail()) != null) {
            throw new IllegalArgumentException("A user with this email already exists. Please try again :)");
        }
        user.setRole("ROLE_USER");
        return userRepository.save(user);
    }

    /**
     * Authenticates a user by email and password
     *
     * @param email    user's email
     * @param password user's password
     * @return the authenticated user, or null if not found
     */
    public User login(String email, String password){
        return userRepository.findByEmailAndPassword(email, password);
    }

    /**
     * Loads user details by email for Spring Security authentication.
     * Automatically assigns "ROLE_ADMIN" if email is "admin@admin.com".
     *
     * @param email the email (username) to look up
     * @return a Spring Security {@link UserDetails} object
     * @throws UsernameNotFoundException if no user with the email is found
     */
    @Override
    public UserDetails loadUserByUsername(String email) throws UsernameNotFoundException {
        User user = userRepository.findByEmail(email);
        if(user == null)
            throw new UsernameNotFoundException(email);
        SimpleGrantedAuthority role = null;
        if(user.getEmail().equals("admin@admin.com")){
            role = new SimpleGrantedAuthority("ROLE_ADMIN");
            user.setRole("ROLE_ADMIN");
        }else{
            role = new SimpleGrantedAuthority("ROLE_USER");
            user.setRole("ROLE_USER");
        }
        return user;
    }
}
