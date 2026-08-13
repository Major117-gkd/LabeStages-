package com.labe.stages.service;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;

@Service
public class EmailService {

    private static final Logger logger = LoggerFactory.getLogger(EmailService.class);

    @Autowired
    private JavaMailSender mailSender;

    @Async
    public void sendEmail(String to, String subject, String text) {
        try {
            SimpleMailMessage message = new SimpleMailMessage();
            message.setFrom("noreply@labestages.univ");
            message.setTo(to);
            message.setSubject(subject);
            message.setText(text);
            
            mailSender.send(message);
            logger.info("Email envoyé à {}", to);
        } catch (Exception e) {
            // On catch les exceptions pour ne pas bloquer l'application si SMTP n'est pas bien configuré
            logger.error("Erreur lors de l'envoi de l'email à {} : {}. (Avez-vous configuré votre serveur SMTP ?)", to, e.getMessage());
        }
    }
}
