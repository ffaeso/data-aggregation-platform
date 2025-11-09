package com.fd.backend.exception;

/** Exception thrown when Google Analytics service operations fail */
public class GoogleAnalyticsException extends RuntimeException {
  public GoogleAnalyticsException(String message) {
    super(message);
  }

  public GoogleAnalyticsException(String message, Throwable cause) {
    super(message, cause);
  }
}
