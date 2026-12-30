package be.iccbxl.pid.reservationsspringboot.config;

import java.util.Locale;

import org.springframework.context.event.EventListener;
import org.springframework.security.authentication.event.InteractiveAuthenticationSuccessEvent;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.i18n.SessionLocaleResolver;

import be.iccbxl.pid.reservationsspringboot.model.User;
import be.iccbxl.pid.reservationsspringboot.repository.UserRepository;
import jakarta.servlet.http.HttpSession;

@Component
public class UserLanguage {

    private final HttpSession session;
    private final UserRepository userRepository;

    public UserLanguage(HttpSession session, UserRepository userRepository) {
        this.session = session;
        this.userRepository = userRepository;
    }

    // À la connexion, le site passe dans la langue du profil
    @EventListener
    public void onLogin(InteractiveAuthenticationSuccessEvent event) {
        User user = userRepository.findByLogin(event.getAuthentication().getName());
        if (user != null) {
            apply(user.getLangue());
        }
    }

    public void apply(String langue) {
        if (langue != null && !langue.isBlank()) {
            session.setAttribute(SessionLocaleResolver.LOCALE_SESSION_ATTRIBUTE_NAME,
                    Locale.forLanguageTag(langue.toLowerCase()));
        }
    }
}