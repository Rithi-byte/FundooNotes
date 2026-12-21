package com.fundoonotes.messaging;

// Message put on the email queue; the consumer sends the email
public record EmailEvent(String to, String subject, String body) {
}
