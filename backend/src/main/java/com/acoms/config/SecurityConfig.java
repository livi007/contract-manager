package com.acoms.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Profile;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.web.SecurityFilterChain;

/**
 * Security configuration — two profiles:
 * dev: all requests permitted (no auth) for local development
 * prod: stateless JWT-ready with COMPLIANCE_OFFICER role for audit endpoints
 */
@Configuration
@EnableWebSecurity
public class SecurityConfig {

    /** DEV — open access, no auth required */
    @Bean
    @Profile("dev")
    public SecurityFilterChain devSecurity(HttpSecurity http) throws Exception {
        http
                .csrf(csrf -> csrf.disable())
                .sessionManagement(sm -> sm.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
                .authorizeHttpRequests(auth -> auth.anyRequest().permitAll());
        return http.build();
    }

    /** PRODUCTION — role-based access for audit endpoints */
    @Bean
    @Profile("!dev")
    public SecurityFilterChain prodSecurity(HttpSecurity http) throws Exception {
        http
                .csrf(csrf -> csrf.disable())
                .sessionManagement(sm -> sm.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
                .authorizeHttpRequests(auth -> auth
                        .requestMatchers("/obligations/*/audit").hasAnyRole("COMPLIANCE_OFFICER", "ADMIN")
                        .requestMatchers("/obligations/audit/recent").hasAnyRole("COMPLIANCE_OFFICER", "ADMIN")
                        .anyRequest().authenticated());
        return http.build();
    }
}
