package com.fd.backend.service;

/**
 * Service interface for monitoring and processing emails.
 */
public interface IEmailMonitorService {
    /**
     * Monitors inbox for unread emails and processes them.
     * Scheduled to run daily at 11:00 AM Malaysian Time.
     */
    void monitorEmails();
}