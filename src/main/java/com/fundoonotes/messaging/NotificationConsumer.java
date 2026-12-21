package com.fundoonotes.messaging;

import com.fundoonotes.service.EmailService;
import lombok.RequiredArgsConstructor;
import org.springframework.jms.annotation.JmsListener;
import org.springframework.stereotype.Component;

// Consumer: runs on its own thread when a message arrives
@Component
@RequiredArgsConstructor
public class NotificationConsumer {

    private final EmailService emailService;

    @JmsListener(destination = QueueNames.EMAIL_QUEUE)
    public void receiveEmail(EmailEvent event) {
        emailService.send(event);
    }
}
