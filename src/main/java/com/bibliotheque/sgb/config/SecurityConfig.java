package com.bibliotheque.sgb.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.AuthenticationSuccessHandler;
import org.springframework.security.web.util.matcher.AntPathRequestMatcher;

@Configuration
@EnableWebSecurity
public class SecurityConfig {

	@Bean
	public SecurityFilterChain filterChain(HttpSecurity http) throws Exception {
	    http
	        .csrf(csrf -> csrf.disable())
	        .authorizeHttpRequests(auth -> auth
	            .requestMatchers("/", "/login", "/css/**", "/js/**", "/images/**").permitAll()
	            
	            // On ajoute les accès pour le catalogue et les livres ici
	            .requestMatchers("/dashboard/**", "/catalogue/**", "/livres/**", "/auteurs/**", "/emprunts/**")
	                .hasRole("BIBLIOTHECAIRE")
	            
	            .requestMatchers("/adherent/**").hasRole("ADHERENT")
	            .anyRequest().authenticated()
	        )

            .formLogin(login -> login
                .loginPage("/login")
                .loginProcessingUrl("/login")
                .successHandler(authenticationSuccessHandler())
                .failureUrl("/login?error=true")
                .permitAll()
            )

            .logout(logout -> logout
                .logoutRequestMatcher(new AntPathRequestMatcher("/logout"))
                .logoutSuccessUrl("/")
                .permitAll()
            );

        return http.build();
    }

    // 🔁 Redirection selon le rôle
    @Bean
    public AuthenticationSuccessHandler authenticationSuccessHandler() {
        return (request, response, authentication) -> {

            var authorities = authentication.getAuthorities();

            for (var auth : authorities) {

                if (auth.getAuthority().equals("ROLE_BIBLIOTHECAIRE")) {
                    response.sendRedirect("/dashboard");
                    return;
                }

                if (auth.getAuthority().equals("ROLE_ADHERENT")) {
                    response.sendRedirect("/adherent/home");
                    return;
                }
            }

            response.sendRedirect("/login?error=true");
        };
    }
    
    
    
    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }
}
