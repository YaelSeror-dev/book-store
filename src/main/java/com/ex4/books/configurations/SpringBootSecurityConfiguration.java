package com.ex4.books.configurations;

import com.ex4.books.services.UserService;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.crypto.password.NoOpPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;

/**
 * Spring Security configuration class that sets up access rules, login/logout behavior,
 * and authentication mechanisms for the application.
 */
@Configuration
public class SpringBootSecurityConfiguration {

    private LoginSuccessHandler loginSuccessHandler;
    private UserDetailsService userService;

    /**
     * Constructor injection for dependencies.
     *
     * @param userService         the user service used for authentication
     * @param loginSuccessHandler handler triggered on successful login
     */
    public SpringBootSecurityConfiguration(UserService userService, LoginSuccessHandler loginSuccessHandler){
        this.userService = userService;
        this.loginSuccessHandler = loginSuccessHandler;
    }

    /**
     * Defines the main security filter chain including route permissions, login,
     * logout configuration, and session management.
     *
     * @param http the {@link HttpSecurity} object to customize
     * @return the configured {@link SecurityFilterChain}
     * @throws Exception in case of configuration errors
     */
    @Bean
    public SecurityFilterChain filterChain(HttpSecurity http) throws Exception {
        http.authorizeHttpRequests( auth -> auth
                .requestMatchers("/users/login", "/login","/","/users/register","/**.jpg","/**.png", "/error", "/books", "/images/**", "/books/search", "/books/view/**", "/staticImages/**").permitAll()
                .anyRequest().authenticated())
                .formLogin( form -> form.loginPage("/users/login").loginProcessingUrl("/users/login").successHandler(loginSuccessHandler).permitAll())
                .logout( logout -> logout.logoutUrl("/logout").logoutSuccessUrl("/users/login").invalidateHttpSession(true).deleteCookies("JSESSIONID").permitAll())
                .sessionManagement(session->session.sessionFixation().newSession());
        return http.build();
    }

    /**
     * Provides the authentication manager bean for use in other components.
     *
     * @param configuration {@link AuthenticationConfiguration} containing the auth manager
     * @return the {@link AuthenticationManager}
     * @throws Exception if authentication setup fails
     */
    @Bean
    public AuthenticationManager authenticationManager(AuthenticationConfiguration configuration) throws Exception {
        return configuration.getAuthenticationManager();
    }

    /**
     * Password encoder bean. Currently using {@link NoOpPasswordEncoder} for simplicity,
     * which should not be used in production.
     *
     * @return the password encoder
     */
    @Bean
    public PasswordEncoder passwordEncoder() {
        return NoOpPasswordEncoder.getInstance();
    }
}
