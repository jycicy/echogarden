package com.echogarden.exception;

/**
 * Thrown when a non-admin user exceeds the weekly guestbook message quota.
 */
public class GuestbookQuotaExceededException extends RuntimeException {

    public GuestbookQuotaExceededException(String message) {
        super(message);
    }
}
