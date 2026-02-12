package com.lealea.mdr.mdr_backend.security;

import lombok.extern.slf4j.Slf4j;
import java.io.IOException;
import org.springframework.security.web.firewall.RequestRejectedException;
import org.springframework.security.web.firewall.RequestRejectedHandler;
import org.springframework.stereotype.Component;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

@Slf4j
@Component
public class RequestRejectedLog implements RequestRejectedHandler {

    @Override
    public void handle(HttpServletRequest request, HttpServletResponse response, 
                       RequestRejectedException requestRejectedException) throws IOException {
        
        log.error("請求被拒: {}", requestRejectedException.getLocalizedMessage(), requestRejectedException);
        sendError(response, HttpServletResponse.SC_BAD_REQUEST, "Error: Rejected");

    }

    private void sendError(HttpServletResponse response, int code, String msg) throws IOException {
        response.setStatus(code);
        response.setContentType("application/json");
        response.getWriter().write(
                "{\"message\": \"" + msg + "\"}");
    }
}