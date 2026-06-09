package com.dbex.LifeSkillSystem.security;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;

@Configuration
@EnableWebSecurity
public class SecurityConfig {

    @Autowired
    private JwtAuthenticationFilter jwtAuthenticationFilter;

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        http
            .csrf(csrf -> csrf.disable()) // Disable CSRF since we are stateless
            .cors(cors -> cors.disable()) // CORS is handled globally in WebConfig
            .sessionManagement(session -> session.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
            .authorizeHttpRequests(auth -> auth
                // Public page and action routes
                .requestMatchers("/", "/index", "/login", "/register", "/category-detail/**", "/detail/**", "/search/**", "/note/**",
                        "/profile", "/my", "/content/create", "/admin/login", "/search", "/category/**", "/api/search/**", "/notifications").permitAll()
                // Public REST API routes
                .requestMatchers("/api/login", "/api/register", "/api/admin/login", "/api/mq/**", "/api/leaderboard/**").permitAll()
                // Static resources
                .requestMatchers("/css/**", "/js/**", "/images/**", "/favicon.ico").permitAll()
                // Role-based auth
                .requestMatchers("/admin", "/admin/**", "/api/admin/**").hasRole("ADMIN")
                .requestMatchers("/api/statistics/**").hasRole("ADMIN")
                .requestMatchers("/api/sensitive-words/**").hasRole("ADMIN")
                .requestMatchers("/api/creator-applications/pending", "/api/creator-applications/approve/**", "/api/creator-applications/reject/**").hasRole("ADMIN")
                .requestMatchers("/api/announcements/create", "/api/announcements/delete/**", "/api/announcements/update/**", "/api/announcements/update-status/**").hasRole("ADMIN")
                .requestMatchers("/user/**", "/api/user/**").hasRole("USER")
                // All other requests require authentication
                .anyRequest().authenticated()
            )
            .addFilterBefore(jwtAuthenticationFilter, UsernamePasswordAuthenticationFilter.class);

        return http.build();
    }
}
