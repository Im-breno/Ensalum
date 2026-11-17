package com.ensalum.config;

import lombok.RequiredArgsConstructor;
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

import java.util.List;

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
                // sem token / token inválido ou expirado -> 401 (o front usa isso para voltar ao login)
                .exceptionHandling(e -> e.authenticationEntryPoint(new HttpStatusEntryPoint(HttpStatus.UNAUTHORIZED)))
                .authorizeHttpRequests(auth -> auth
                        .requestMatchers(HttpMethod.POST, "/login").permitAll()                 //LOGIN
                        .requestMatchers(HttpMethod.POST, "/professor/criar").hasRole("ADMIN")
                        .requestMatchers(HttpMethod.GET, "/professor").hasRole("ADMIN")
                        .requestMatchers(HttpMethod.PATCH, "/professor/{id}/status").hasRole("ADMIN")
                        .requestMatchers(HttpMethod.GET, "/salas", "/salas/busca", "/salas/opcoes").permitAll() //SALAS
                        .requestMatchers(HttpMethod.POST, "/salas/criar").hasRole("ADMIN")
                        .requestMatchers(HttpMethod.PUT, "/salas/{id}").hasRole("ADMIN")
                        .requestMatchers(HttpMethod.DELETE, "/salas/{id}").hasRole("ADMIN")
                        .requestMatchers(HttpMethod.GET, "/recursos").permitAll()               //RECURSOS
                        .requestMatchers(HttpMethod.POST, "/recursos").hasRole("ADMIN")
                        .requestMatchers(HttpMethod.PUT, "/recursos/{id}").hasRole("ADMIN")
                        .requestMatchers(HttpMethod.DELETE, "/recursos/{id}").hasRole("ADMIN")
                        .requestMatchers(HttpMethod.GET, "/reservas/minhas", "/reservas/minhas/hoje").hasRole("PROFESSOR") //RESERVAS
                        .requestMatchers(HttpMethod.POST, "/reservas").hasRole("PROFESSOR")
                        .requestMatchers(HttpMethod.GET, "/reservas").hasRole("ADMIN")
                        .requestMatchers(HttpMethod.DELETE, "/reservas/{id}").permitAll()
                        .requestMatchers(HttpMethod.POST, "/admin").hasRole("ADMIN")
                        .anyRequest().authenticated())
                .addFilterBefore(filtroToken, UsernamePasswordAuthenticationFilter.class)
                .build();
    }

    /**
     * Permite o front chamar a API: localhost / 127.0.0.1 em qualquer porta (Live Server etc.) e a
     * origem "null", que é a que o navegador envia quando a página é aberta direto do disco (file://).
     * Só para desenvolvimento: em produção, restrinja às origens reais.
     */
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
