package com.ebank.service;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Service;

@Service
public class EmailService {
    
    @Autowired
    private JavaMailSender mailSender;
    
    @Value("${spring.mail.username}")
    private String fromEmail;
    
    public void sendLoginCredentials(String toEmail, String login, String password) {
        try {
            SimpleMailMessage message = new SimpleMailMessage();
            message.setFrom(fromEmail);
            message.setTo(toEmail);
            message.setSubject("Vos identifiants de connexion - Ismail&Saad Bank");
            message.setText(String.format(
                "Bonjour,\n\n" +
                "Vos identifiants de connexion pour accéder à votre compte bancaire sont :\n\n" +
                "Login : %s\n" +
                "Mot de passe : %s\n\n" +
                "Veuillez conserver ces informations en sécurité.\n\n" +
                "Cordialement,\n" +
                "L'équipe Ismail&Saad Bank",
                login, password
            ));
            
            mailSender.send(message);
        } catch (Exception e) {
            // Log l'erreur mais ne pas bloquer la création du compte
            System.err.println("Erreur lors de l'envoi de l'email: " + e.getMessage());
        }
    }
}

