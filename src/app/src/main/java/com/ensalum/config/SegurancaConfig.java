package com.ensalum.config;

import java.util.List;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.HttpStatusEntryPoint;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.CorsConfigurationSource;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;

import lombok.RequiredArgsConstructor;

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
                .cors(Customizer.withDefaults())
                .sessionManagement(s -> s.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
                .exceptionHandling(e -> e.authenticationEntryPoint(new HttpStatusEntryPoint(HttpStatus.UNAUTHORIZED)))
                .authorizeHttpRequests(auth -> auth
                        .requestMatchers(HttpMethod.GET,
                                "/",
                                "/index.html",
                                "/favicon.ico",
                                "/admin/**",
                                "/agenda/**",
                                "/busca/**",
                                "/cadastro_professores/**",
                                "/cadastro_recursos/**",
                                "/cadastro_sala/**",
                                "/editar_sala/**",
                                "/js/**",
                                "/login/**",
                                "/menu/**",
                                "/reserva/**"
                        ).permitAll()
                         .requestMatchers("/v3/api-docs/**", "/swagger-ui.html","/swagger-ui/**").permitAll()
                        .requestMatchers(HttpMethod.POST, "/login", "/login/visitante").permitAll()
                        .requestMatchers(HttpMethod.POST, "/professor/criar").hasRole("ADMIN")
                        .requestMatchers(HttpMethod.GET, "/professor").hasRole("ADMIN")
                        .requestMatchers(HttpMethod.PATCH, "/professor/{id}/status").hasRole("ADMIN")
                        .requestMatchers(HttpMethod.GET, "/salas/busca").hasAnyRole("ADMIN", "PROFESSOR", "VISITANTE")
                        .requestMatchers(HttpMethod.GET, "/salas", "/salas/opcoes").hasAnyRole("ADMIN", "PROFESSOR")
                        .requestMatchers(HttpMethod.POST, "/salas/criar").hasRole("ADMIN")
                        .requestMatchers(HttpMethod.PUT, "/salas/{id}").hasRole("ADMIN")
                        .requestMatchers(HttpMethod.DELETE, "/salas/{id}").hasRole("ADMIN")
                        .requestMatchers(HttpMethod.GET, "/recursos").hasAnyRole("ADMIN", "PROFESSOR", "VISITANTE")
                        .requestMatchers(HttpMethod.POST, "/recursos").hasRole("ADMIN")
                        .requestMatchers(HttpMethod.PUT, "/recursos/{id}").hasRole("ADMIN")
                        .requestMatchers(HttpMethod.DELETE, "/recursos/{id}").hasRole("ADMIN")
                        .requestMatchers(HttpMethod.GET, "/reservas/minhas", "/reservas/minhas/hoje", "/reservas/minhas/semanais").hasRole("PROFESSOR")
                        .requestMatchers(HttpMethod.GET, "/reservas/semanais").hasRole("ADMIN")
                        .requestMatchers(HttpMethod.POST, "/reservas").hasRole("PROFESSOR")
                        .requestMatchers(HttpMethod.GET, "/reservas").hasRole("ADMIN")
                        .requestMatchers(HttpMethod.DELETE, "/reservas/{id}").hasRole("PROFESSOR")
                        .requestMatchers(HttpMethod.POST, "/admin").hasRole("ADMIN")
                        .anyRequest().authenticated())
                .addFilterBefore(filtroToken, UsernamePasswordAuthenticationFilter.class)
                .build();
    }

    @Bean
    public CorsConfigurationSource corsConfigurationSource() {
        CorsConfiguration config = new CorsConfiguration();
        config.setAllowedOrigins(List.of("null"));
        config.setAllowedOriginPatterns(List.of("http://localhost:*", "http://127.0.0.1:*"));
        config.setAllowedMethods(List.of("GET", "POST", "PUT", "PATCH", "DELETE", "OPTIONS"));
        config.setAllowedHeaders(List.of("Authorization", "Content-Type"));

        UrlBasedCorsConfigurationSource source = new UrlBasedCorsConfigurationSource();
        source.registerCorsConfiguration("/**", config);
        return source;
    }

    @Bean
    public AuthenticationManager authenticationManager(AuthenticationConfiguration config) throws Exception {
        return config.getAuthenticationManager();
    }
}