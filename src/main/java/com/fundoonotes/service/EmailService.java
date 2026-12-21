package com.fundoonotes.service;

import com.fundoonotes.messaging.EmailEvent;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.MailException;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Service;

// Sends the email if a mail server is set (spring.mail.host), otherwise writes it to the log
@Slf4j
@Service
@RequiredArgsConstructor
public class EmailService {

    private final ObjectProvider<JavaMailSender> mailSender;

    @Value("${spring.mail.username:no-reply@fundoonotes.com}")
    private String from;

    public void send(EmailEvent event) {
        JavaMailSender sender = mailSender.getIfAvailable();
        if (sender == null) {
            log.info("EMAIL to {} | {} | {}", event.to(), event.subject(), event.body().replace("\n", " "));
            return;
        }
        SimpleMailMessage message = new SimpleMailMessage();
        message.setFrom(from);
        message.setTo(event.to());
        message.setSubject(event.subject());
        message.setText(event.body());
        try {
            sender.send(message);
            log.info("Email sent to {}: {}", event.to(), event.subject());
        } catch (MailException e) {
            log.error("Could not send email to {}: {}", event.to(), e.getMessage());
        }
    }
}
