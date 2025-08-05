package com.ex4.books.Interceptors;

import com.ex4.books.services.BookService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerInterceptor;

import java.util.HashSet;
import java.util.Set;

/**
 * Intercepts incoming HTTP requests to perform spesific logic before request handling.
 * Specifically, this interceptor is used to detect when a user navigates away from the
 * book edit page without saving (i.e., not via POST), and then it releases any lock on
 * the book they were editing.
 */
@Component
public class RequestInterceptor implements HandlerInterceptor {

    @Autowired
    private BookService bookService;

    /**
     * This method runs before the actual controller handles the request.
     * It checks if the request came from the book edit page (based on the "Referer" header),
     * and if it's not a POST request, it assumes the user navigated away or refreshes or navigated
     * to the page (pressed enter on the existing http address).
     * In that case, it removes the session attribute `"editBook"` and calls `unlockBook()`
     * on the corresponding book.
     *
     * @param request the incoming HTTP request
     * @param response the HTTP response
     * @param handler the handler object (e.g., controller method)
     * @return true to continue the request flow
     * @throws Exception in case of errors
     */
    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) throws Exception {
        String requestURL = request.getRequestURL().toString();
        String method = request.getMethod();
        String referer = request.getHeader("Referer");

        if( (referer == null && requestURL.contains("/books/edit/")|| referer != null && referer.contains("/books/edit/")) && !method.equals("POST") && requestURL.indexOf(".") == -1 ) {
            // Upon http get by the admin that locked the book,  the code will unlock but the controller will lock again
            if(request.getSession().getAttribute("editBook") != null) {
                Long bookId = (Long) request.getSession().getAttribute("editBook");
                request.getSession().removeAttribute("editBook");
                bookService.unlockBook(bookId);
            }
        }
        return HandlerInterceptor.super.preHandle(request, response, handler);
    }
}
