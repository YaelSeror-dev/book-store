package com.ex4.books.configurations;

import com.ex4.books.Interceptors.RequestInterceptor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.InterceptorRegistry;
import org.springframework.web.servlet.config.annotation.ResourceHandlerRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

/**
 * Web MVC configuration for handling custom resource paths and interceptors.
 * <p>
 * This configuration:
 * <ul>
 *     <li>Maps image URLs (e.g. /images/**) to the local file system path {@code image_uploads}.</li>
 *     <li>Registers a custom {@link RequestInterceptor} to intercept all HTTP requests.</li>
 * </ul>
 */
@Configuration
public class WebImagesConfig implements WebMvcConfigurer {
    @Autowired
    private RequestInterceptor requestInterceptor;

    /**
     * Configures the resource handler to serve images stored in the {@code image_uploads} directory
     * through the {@code /images/**} URL pattern.
     *
     * @param registry the {@link ResourceHandlerRegistry} used to add resource handlers
     */
    @Override
    public void addResourceHandlers(ResourceHandlerRegistry registry){
        registry.addResourceHandler("/images/**").addResourceLocations("file:image_uploads");
    }

    /**
     * Registers the {@link RequestInterceptor} to intercept all incoming HTTP requests.
     *
     * @param registry the {@link InterceptorRegistry} used to register interceptors
     */
    @Override
    public void addInterceptors(InterceptorRegistry registry) {
        registry.addInterceptor(requestInterceptor).addPathPatterns("/**");
    }
}
