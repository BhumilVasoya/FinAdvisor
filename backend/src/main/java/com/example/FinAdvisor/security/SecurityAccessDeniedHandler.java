package com.example.FinAdvisor.security;

import io.jsonwebtoken.io.IOException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.web.access.AccessDeniedHandler;
import org.springframework.stereotype.Component;

@Component
public class SecurityAccessDeniedHandler implements AccessDeniedHandler {
    private static final Logger logger =
            LoggerFactory.getLogger(SecurityAccessDeniedHandler.class);

    @Override
    public void handle(HttpServletRequest request,
                       HttpServletResponse response,
                       AccessDeniedException ex)
            throws IOException {

        logger.error("403 Forbidden - User: {} attempted to access: {}",
                request.getUserPrincipal() != null ?
                        request.getUserPrincipal().getName() : "Anonymous",
                request.getRequestURI());

        try {
            response.sendError(HttpServletResponse.SC_FORBIDDEN, "Access Denied");
        } catch (java.io.IOException e) {
            throw new RuntimeException(e);
        }
    }
}
