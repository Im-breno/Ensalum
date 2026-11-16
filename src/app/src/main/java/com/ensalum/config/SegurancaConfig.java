package com.ensalum.config;

import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;

@Configuration
@EnableWebSecurity
@RequiredArgsConstructor
public class SegurancaConfig {

    private final FiltroToken filtroToken;

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    @Bean
    public SecurityFilterChain filterChain(HttpSecurity http) throws Exception {
        return http
                .csrf(csrf -> csrf.disable())
                .sessionManagement(s -> s.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
                .authorizeHttpRequests(auth -> auth
                        .requestMatchers(HttpMethod.POST, "/login").permitAll()                 //LOGIN
                        .requestMatchers(HttpMethod.POST, "/professor").permitAll()             //PROFESSOR
                        .requestMatchers(HttpMethod.POST, "/professor/criar").hasRole("ADMIN")
                        .requestMatchers(HttpMethod.GET, "/salas").permitAll()                  //SALAS
                        .requestMatchers(HttpMethod.POST, "/salas/criar").hasRole("ADMIN")
                        .requestMatchers(HttpMethod.PUT, "/salas/{id}").hasRole("ADMIN")
                        .requestMatchers(HttpMethod.DELETE, "/salas/{id}").hasRole("ADMIN")
                        .requestMatchers(HttpMethod.GET, "/recursos").permitAll()               //RECURSOS
                        .requestMatchers(HttpMethod.POST, "/recursos/criar").hasRole("ADMIN")
                        .requestMatchers(HttpMethod.PUT, "/recursos/{id}").hasRole("ADMIN")
                        .requestMatchers(HttpMethod.DELETE, "/recursos/{id}").hasRole("ADMIN")
                        .requestMatchers(HttpMethod.POST, "/admin").hasRole("ADMIN")
                        .anyRequest().authenticated())
                .addFilterBefore(filtroToken, UsernamePasswordAuthenticationFilter.class)
                .build();
    }

    @Bean
    public AuthenticationManager authenticationManager(AuthenticationConfiguration config) throws Exception {
        return config.getAuthenticationManager();
    }
}