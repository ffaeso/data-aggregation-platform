package com.fd.backend.controller;

import jakarta.servlet.http.HttpServletRequest;
import org.springframework.boot.web.servlet.error.ErrorController;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.RequestMapping;

/**
 * Controller to handle Single Page Application (SPA) routing.
 * Returns index.html for 404 errors on non-API routes so React Router can handle client-side routing.
 */
@Controller
public class SpaController implements ErrorController {

  /**
   * Handle errors by returning index.html for non-API 404s.
   * This allows React Router to handle client-side routes like /dashboard, /login, etc.
   * API routes will still return proper JSON error responses.
   */
  @RequestMapping("/error")
  public String handleError(HttpServletRequest request) {
    String path = (String) request.getAttribute("jakarta.servlet.error.request_uri");

    // If it's an API request, let Spring handle it normally (returns JSON error)
    if (path != null && path.startsWith("/api/")) {
      return "forward:/error"; // Let default error handling work for API
    }

    // For all other routes (SPA routes), return index.html
    return "forward:/index.html";
  }
}
