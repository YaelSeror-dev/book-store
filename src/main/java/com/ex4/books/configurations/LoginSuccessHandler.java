package com.ex4.books.configurations;

import com.ex4.books.entities.User;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.security.core.Authentication;
import org.springframework.security.web.authentication.AuthenticationSuccessHandler;
import org.springframework.stereotype.Component;
import java.io.IOException;

/**
 * Custom authentication success handler that stores the authenticated {@link User}
 * in the HTTP session and redirects to the home page upon successful login.
 */
@Component
public class LoginSuccessHandler implements AuthenticationSuccessHandler {
    /**
     * This method is triggered after a successful authentication.
     * It stores the authenticated user in the session and redirects to the root URL.
     *
     * @param request        the {@link HttpServletRequest}
     * @param response       the {@link HttpServletResponse}
     * @param authentication the {@link Authentication} object containing the authenticated user
     * @throws IOException      in case of input/output errors
     * @throws ServletException in case of servlet errors
     */
    @Override
    public void onAuthenticationSuccess(HttpServletRequest request, HttpServletResponse response, Authentication authentication) throws IOException, ServletException {
        User user = (User)authentication.getPrincipal();
        request.getSession().setAttribute("user", user);
        response.sendRedirect("/");
    }
}
