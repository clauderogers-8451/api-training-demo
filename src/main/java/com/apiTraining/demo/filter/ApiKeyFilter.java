package com.apiTraining.demo.filter;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.util.List;

@Component
public class ApiKeyFilter extends OncePerRequestFilter {

    @Value("${api.key}")
    private String configuredKey;

    // This filter only applies to write operations
    private static final List<String> PROTECTED_METHODS = List.of("POST", "PUT", "DELETE");

    @Override
    protected void doFilterInternal(HttpServletRequest request,
                                    HttpServletResponse response,
                                    FilterChain filterChain) throws ServletException, IOException {

        String method = request.getMethod();

        if (PROTECTED_METHODS.contains(method)) {
            // TODO 5.1: Extract the value of the "X-API-Key" header from the request
            String providedKey = null; // replace this line

            // TODO 5.2: If providedKey is null or does not match configuredKey, reject the request
            // Hint: use response.sendError(HttpServletResponse.SC_UNAUTHORIZED, "Invalid or missing API key")
            // Hint: call return after sending the error so the filter chain does not continue
        }

        filterChain.doFilter(request, response);
    }
}
