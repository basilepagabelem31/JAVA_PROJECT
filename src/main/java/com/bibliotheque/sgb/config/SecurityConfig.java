package com.bibliotheque.sgb.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.crypto.password.NoOpPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.util.matcher.AntPathRequestMatcher;

@Configuration
@EnableWebSecurity
public class SecurityConfig {

    @Bean
    public SecurityFilterChain filterChain(HttpSecurity http) throws Exception {
        http
            .csrf(csrf -> csrf.disable()) // Désactivé pour le développement
            
            .authorizeHttpRequests(auth -> auth
                // On autorise l'accès public à la racine, au login et aux assets statiques
                .requestMatchers("/", "/login", "/css/**", "/js/**", "/images/**").permitAll()
                // Tout le reste (dashboard, auteurs, livres...) demande une connexion
                .anyRequest().authenticated()
            )
            
            .formLogin(login -> login
                .loginPage("/login") // Nom de ton fichier login.html via le Controller
                .loginProcessingUrl("/login") // L'URL soumise par le formulaire HTML
                .defaultSuccessUrl("/dashboard", true)
                .failureUrl("/login?error=true")
                .permitAll() // Autorise l'accès au formulaire de login sans être connecté
            )
            
            .logout(logout -> logout
                .logoutRequestMatcher(new AntPathRequestMatcher("/logout"))
                .logoutSuccessUrl("/")
                .permitAll()
            );
        
        return http.build();
    }

    @Bean
    public PasswordEncoder passwordEncoder() {
        // Utilisation temporaire pour test (mots de passe en clair dans la console/DB)
        return NoOpPasswordEncoder.getInstance();
    }
}