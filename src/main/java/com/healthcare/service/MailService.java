package com.healthcare.service;

import org.springframework.stereotype.Service;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.beans.factory.annotation.Value;

@Service
public class MailService {

    private final JavaMailSender mailSender;
    private final String defaultFrom;

    public MailService(JavaMailSender mailSender,
                       @Value("${spring.mail.from:${spring.mail.username}}") String defaultFrom) {
        this.mailSender = mailSender;
        this.defaultFrom = defaultFrom;
    }

    public void send(String to, String subject, String body) {
        try {
            SimpleMailMessage msg = new SimpleMailMessage();
            msg.setFrom(defaultFrom);
            msg.setTo(to);
            msg.setSubject(subject);
            msg.setText(body);
            mailSender.send(msg);
        } catch (Exception ex) {
            // Fallback log so the action doesn't crash the app if SMTP is misconfigured
            System.out.println("[MailService] Failed to send. To: " + to + " | Subj: " + subject + "\n" + body + "\nCause: " + ex.getMessage());
        }
    }
}
