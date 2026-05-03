package com.etherium.roaster_management.controller;

import jakarta.servlet.http.HttpServletRequest;
import org.springframework.boot.web.error.ErrorAttributeOptions;
import org.springframework.boot.web.servlet.error.ErrorAttributes;
import org.springframework.boot.web.servlet.error.ErrorController;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.context.request.ServletWebRequest;

import java.util.Map;

@Controller
public class CustomErrorController implements ErrorController {

    private final ErrorAttributes errorAttributes;

    public CustomErrorController(ErrorAttributes errorAttributes) {
        this.errorAttributes = errorAttributes;
    }

    @RequestMapping("/error")
    public ResponseEntity<Map<String, Object>> handleError(HttpServletRequest request) {
        // Convert HttpServletRequest to WebRequest using ServletWebRequest
        ServletWebRequest webRequest = new ServletWebRequest(request);

        // Fetch error attributes
        Map<String, Object> errorAttributes = this.errorAttributes.getErrorAttributes(
                webRequest, ErrorAttributeOptions.of(ErrorAttributeOptions.Include.MESSAGE, ErrorAttributeOptions.Include.BINDING_ERRORS));

        // Get the HTTP status code, default to 500 if not present
        Integer status = (Integer) errorAttributes.getOrDefault("status", HttpStatus.INTERNAL_SERVER_ERROR.value());

        // Add a custom message or additional debug information
        errorAttributes.put("customMessage", "An unexpected error occurred. Please contact support if the issue persists.");

        // Return a structured JSON response
        return ResponseEntity.status(status)
                .header("Content-Type", "application/json")
                .body(errorAttributes);
    }
}
