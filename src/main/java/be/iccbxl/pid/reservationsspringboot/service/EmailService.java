package be.iccbxl.pid.reservationsspringboot.service;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.MailException;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Service;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class EmailService {

    private static final Logger logger = LoggerFactory.getLogger(EmailService.class);

    private final JavaMailSender mailSender;

    @Value("${spring.application.frontend-url}")
    private String frontendUrl;

    public void sendPasswordResetMail(String to, String token) {
        String url = frontendUrl + "/reset-password?token=" + token;

        send(to, "Réinitialisation du mot de passe",
                "Vous avez demandé la réinitialisation du mot de passe.\n\n"
                        + "Cliquez sur le lien suivant pour réinitialiser votre mot de passe :\n" + url
                        + "\n\nCe lien expire dans 1 heure.\nSi vous n'avez pas demandé cela, ignorez cet e-mail.");
    }

    public void sendRegistrationMail(String to, String firstname, String login) {
        send(to, "Bienvenue sur Réservations",
                "Bonjour " + firstname + ",\n\n"
                        + "Votre inscription est confirmée. Votre login est : " + login + "\n\n"
                        + "Vous pouvez vous connecter ici :\n" + frontendUrl + "/login\n\n"
                        + "À bientôt !");
    }

    // Un problème d'envoi est noté dans la console, mais ne bloque pas l'utilisateur
    private void send(String to, String subject, String text) {
        SimpleMailMessage message = new SimpleMailMessage();
        message.setTo(to);
        message.setSubject(subject);
        message.setText(text);

        try {
            mailSender.send(message);
        } catch (MailException e) {
            logger.error("Échec de l'envoi de l'email \"{}\"", subject, e);
        }
    }
}