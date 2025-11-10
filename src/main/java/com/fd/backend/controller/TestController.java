package com.fd.backend.controller;

import com.fd.backend.service.IEmailMonitorService;
import com.fd.backend.service.impl.EmailMonitorServiceImpl;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/api/test")
@CrossOrigin(origins = "*")
public class TestController {

    private final EmailMonitorServiceImpl emailService;

    public TestController(IEmailMonitorService emailService) {
        this.emailService = (EmailMonitorServiceImpl) emailService;
    }

    @GetMapping("/check-email")
    public Map<String, String> checkEmailNow() {
        Map<String, String> response = new HashMap<>();

        try {
            emailService.testEmailNow();
            response.put("status", "success");
            response.put("message", "Email check completed. Check console for results!");

        } catch (Exception e) {
            response.put("status", "error");
            response.put("message", "Error: " + e.getMessage());
        }

        return response;
    }

    @GetMapping("/status")
    public Map<String, String> getStatus() {
        Map<String, String> response = new HashMap<>();
        response.put("status", "running");
        response.put("message", "Email monitor is active");
        response.put("endpoint", "GET /api/test/check-email");
        return response;
    }
}