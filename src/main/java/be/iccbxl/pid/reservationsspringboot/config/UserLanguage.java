package be.iccbxl.pid.reservationsspringboot.config;

import java.util.Locale;

import org.springframework.context.event.EventListener;
import org.springframework.security.authentication.event.InteractiveAuthenticationSuccessEvent;
import org.springframework.stereotype.Component;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;
import org.springframework.web.servlet.LocaleResolver;

import be.iccbxl.pid.reservationsspringboot.model.User;
import be.iccbxl.pid.reservationsspringboot.repository.UserRepository;

@Component
public class UserLanguage {

    private final LocaleResolver localeResolver;
    private final UserRepository userRepository;

    public UserLanguage(LocaleResolver localeResolver, UserRepository userRepository) {
        this.localeResolver = localeResolver;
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
        ServletRequestAttributes context = (ServletRequestAttributes) RequestContextHolder.getRequestAttributes();

        if (context != null && langue != null && !langue.isBlank()) {
            localeResolver.setLocale(context.getRequest(), context.getResponse(),
                    Locale.forLanguageTag(langue.toLowerCase()));
        }
    }
}