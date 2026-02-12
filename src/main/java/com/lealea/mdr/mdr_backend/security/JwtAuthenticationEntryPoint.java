package com.lealea.mdr.mdr_backend.security;

import java.io.IOException;

import org.springframework.security.core.AuthenticationException;
import org.springframework.security.web.AuthenticationEntryPoint;
import org.springframework.stereotype.Component;

import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

@Component
public class JwtAuthenticationEntryPoint implements AuthenticationEntryPoint {

    @Override
    public void commence(HttpServletRequest request, HttpServletResponse response,
            AuthenticationException authException) throws IOException, ServletException {

        // System.out.println(response.getStatus() + " : " + authException.getMessage());

        if (response.getStatus() == 404) {
            sendError(response, HttpServletResponse.SC_NOT_FOUND, "Error: Not Found");
        } else if (response.getStatus() == 400) {
            sendError(response, HttpServletResponse.SC_BAD_REQUEST, "Error: Bad Request");
        } else if (response.getStatus() == 413) {
            sendError(response, HttpServletResponse.SC_REQUEST_ENTITY_TOO_LARGE, "Error: Request Entity Too Large");
        } else if (response.getStatus() == 401) {
            sendError(response, HttpServletResponse.SC_UNAUTHORIZED, "Error: Unauthorized");
        } else {
            sendError(response, HttpServletResponse.SC_UNAUTHORIZED, "Error: Unauthorized");
        }

    }

    private void sendError(HttpServletResponse response, int code, String msg) throws IOException {
        response.setStatus(code);
        response.setContentType("application/json");
        response.getWriter().write(
                "{\"message\": \"" + msg + "\"}");
    }
}
