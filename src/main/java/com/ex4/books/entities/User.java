package com.ex4.books.entities;

import jakarta.persistence.*;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;

import java.util.Collection;
import java.util.List;

/**
 * Represents a user in the system, including authentication details.
 * Implements Spring Security's {@link UserDetails} for integration with security.
 */
@Entity
public class User implements UserDetails{

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotBlank(message="First name is required")
    @Size(min=2, max=30, message="First name must be between 2 and 30 characters")
    private String firstName;

    @NotBlank(message="Last name is required")
    @Size(min=2, max=30, message="Last name must be between 2 and 30 characters")
    private String lastName;

    @Column(unique = true)
    @NotBlank(message="Email is required")
    @Email(message="Invalid email format")
    private String email;

    @NotBlank(message="Password is required")
    @Size(min=6, message="Password must be at least 6 characters")
    private String password;

    private String role;

    @OneToMany(mappedBy = "user")
    private List<Review> reviews;

    public User() {}

    /**
     * Constructs a user with default role "ROLE_USER".
     *
     * @param firstName user's first name
     * @param lastName  user's last name
     * @param email     user's email (username)
     * @param password  user's password
     */
    public User(String firstName, String lastName, String email, String password) {
        this(firstName, lastName, email, password, "ROLE_USER");
    }

    /**
     * Constructs a user with specified role.
     *
     * @param firstName user's first name
     * @param lastName  user's last name
     * @param email     user's email (username)
     * @param password  user's password
     * @param role      user's role
     */
    public User(String firstName, String lastName, String email, String password, String role) {
        this.firstName = firstName;
        this.lastName = lastName;
        this.email = email;
        this.password = password;
        this.role = role;
    }

    public String getRole() {
        return role;
    }

    public List<Review> getReviews() {
        return reviews;
    }

    public void setReviews(List<Review> reviews) {
        this.reviews = reviews;
    }

    public void setRole(String role){
        this.role = role;
    }
    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getFirstName() {
        return firstName;
    }

    public void setFirstName(String firstName) {
        this.firstName = firstName;
    }

    public String getLastName() {
        return lastName;
    }

    public void setLastName(String lastName) {
        this.lastName = lastName;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getPassword() {
        return password;
    }

    public void setPassword(String password) {
        this.password = password;
    }

    /**
     * Returns the full name of the user.
     *
     * @return the full name in "First Last" format
     */
    public String fullName(){
        return firstName + " " + lastName;
    }

    /**
     * Returns the authorities granted to the user.
     * Used by Spring Security.
     */
    @Override
    public Collection<? extends GrantedAuthority> getAuthorities() {
        return List.of(new SimpleGrantedAuthority(role));
    }

    /**
     * Returns the username used to authenticate the user.
     * In this case, it's the email address.
     */
    @Override
    public String getUsername() {
        return email;
    }

    /**
     * Compares two users by their ID.
     */
    @Override
    public boolean equals(Object obj){
        if(!(obj instanceof User)){
            return false;
        }
        return this.id.equals(((User)obj).id);
    }
}
