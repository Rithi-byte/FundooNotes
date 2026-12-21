package com.fundoonotes.messaging;

/*
Add JMS-style async flow for notifications and background tasks.
*/
// Names of the queues, in one place
public final class QueueNames {

    public static final String EMAIL_QUEUE = "email.queue";
    public static final String REMINDER_QUEUE = "reminder.queue";
    public static final String NOTES_EXCHANGE = "notes.exchange";

    private QueueNames() {
    }
}
