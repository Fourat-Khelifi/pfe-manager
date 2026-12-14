package com.example.pfemanager.security;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;

@Configuration
public class SecurityConfig {

    @Bean
    SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        return http
                .authorizeHttpRequests(authorize -> authorize
                        .requestMatchers("/login", "/signup").permitAll()
                        .requestMatchers("/etudiant/**").hasRole("ETUDIANT")
                        .requestMatchers("/enseignant/**").hasRole("ENSEIGNANT")
                        .requestMatchers("/admin/**").hasRole("ADMINISTRATEUR")
                        .anyRequest().authenticated())
                .formLogin(form -> form
                        .loginPage("/login")
                        .loginProcessingUrl("/login")
                        .usernameParameter("email")
                        .successHandler((request, response, authentication) -> {
                            String targetUrl = authentication.getAuthorities().stream()
                                    .map(authority -> authority.getAuthority())
                                    .map(role -> switch (role) {
                                        case "ROLE_ETUDIANT" -> "/etudiant";
                                        case "ROLE_ENSEIGNANT" -> "/enseignant";
                                        case "ROLE_ADMINISTRATEUR" -> "/admin";
                                        default -> throw new IllegalStateException("Rôle non pris en charge : " + role);
                                    })
                                    .findFirst()
                                    .orElseThrow(() -> new IllegalStateException("Aucun rôle attribué à l'utilisateur."));
                            response.sendRedirect(request.getContextPath() + targetUrl);
                        })
                        .permitAll())
                .logout(logout -> logout.logoutSuccessUrl("/login?logout"))
                .build();
    }

    @Bean
    PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }
}
