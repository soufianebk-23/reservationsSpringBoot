package be.iccbxl.pid.reservationsspringboot.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder.BCryptVersion;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.HttpStatusEntryPoint;
import org.springframework.security.web.authentication.LoginUrlAuthenticationEntryPoint;

@Configuration
public class SpringSecurityConfig {

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder(BCryptVersion.$2Y, 12);
    }

    @Bean
    public SecurityFilterChain configure(HttpSecurity http) throws Exception {
        return http
                // CSRF désactivé uniquement pour l'API (pas de formulaires)
                .csrf(csrf -> csrf.ignoringRequestMatchers("/api/**"))

                .authorizeHttpRequests(auth -> auth
                        // API
                        .requestMatchers(HttpMethod.GET, "/api/artists", "/api/artists/**").permitAll()
                        .requestMatchers("/api/admin/**").hasRole("ADMIN")
                        .requestMatchers("/swagger-ui.html", "/swagger-ui/**", "/v3/api-docs/**").permitAll()
                        .requestMatchers(HttpMethod.GET, "/api/availability/**").permitAll()
                        .requestMatchers("/cart", "/cart/items/**").permitAll()
                        .requestMatchers(HttpMethod.GET, "/representations/*/book").permitAll()

                        // Site web

                        .requestMatchers("/artists/create", "/artists/*/edit").hasRole("ADMIN")
                        .requestMatchers(HttpMethod.POST, "/artists/**").hasRole("ADMIN")
                        .requestMatchers(HttpMethod.PUT, "/artists/**").hasRole("ADMIN")
                        .requestMatchers(HttpMethod.DELETE, "/artists/**").hasRole("ADMIN")
                        .requestMatchers(HttpMethod.GET,
                                "/shows", "/shows/*", "/representations", "/representations/*",
                                "/artists", "/artists/*", "/locations", "/locations/*",
                                "/types", "/types/*", "/localities", "/localities/*").permitAll()
                        .requestMatchers("/").permitAll()
                        .requestMatchers("/login", "/login**", "/css/**", "/js/**", "/images/**",
                                "/forgot-password", "/reset-password", "/reset-success",
                                "/register", "/error").permitAll()
                        .requestMatchers("/admin", "/admin/**").hasRole("ADMIN")
                        .requestMatchers("/admin", "/admin/**").hasRole("ADMIN")
                        .requestMatchers("/user").hasRole("MEMBER")
                        .anyRequest().authenticated()
                )

                // Authentification HTTP Basic pour les clients de l'API
                .httpBasic(Customizer.withDefaults())

                .formLogin(form -> form
                        .loginPage("/login")
                        .usernameParameter("login")
                        .failureUrl("/login?loginError=true")
                        .permitAll()
                )
                .logout(logout -> logout
                        .logoutSuccessUrl("/login?logoutSuccess=true")
                        .permitAll()
                )

                .exceptionHandling(exception -> exception
                        // API : réponse 401 au lieu d'une redirection vers la page de connexion
                        .defaultAuthenticationEntryPointFor(
                                new HttpStatusEntryPoint(HttpStatus.UNAUTHORIZED),
                                request -> request.getRequestURI().startsWith("/api/"))
                        // Site web : redirection vers la page de connexion, comme avant
                        .defaultAuthenticationEntryPointFor(
                                new LoginUrlAuthenticationEntryPoint("/login?loginRequired=true"),
                                request -> true)
                )
                .build();
    }
}