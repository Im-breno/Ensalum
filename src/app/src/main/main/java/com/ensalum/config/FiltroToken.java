package com.ensalum.config;

import com.ensalum.database.model.ProfessorEntity;
import com.ensalum.database.repository.IProfessorRepository;
import com.ensalum.service.TokenService;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;

@Component
@RequiredArgsConstructor
public class FiltroToken extends OncePerRequestFilter {

    private final TokenService tokenService;
    private final IProfessorRepository professorRepository;

    @Override
    protected void doFilterInternal(HttpServletRequest request,
                                    HttpServletResponse response,
                                    FilterChain filterChain) throws ServletException, IOException {

        String token = recuperarToken(request);

        if (token != null) {
            String email = tokenService.validarToken(token);

            if (email != null) {
                String funcao = tokenService.validarFuncao(token);
                if ("VISITANTE".equals(funcao) && "visitante".equals(email)) {
                    var autoridade = new org.springframework.security.core.authority.SimpleGrantedAuthority("ROLE_VISITANTE");
                    var autenticacao = new UsernamePasswordAuthenticationToken(
                            "visitante", null, java.util.List.of(autoridade));
                    SecurityContextHolder.getContext().setAuthentication(autenticacao);
                } else {
                    professorRepository.findByEmail(email).filter(ProfessorEntity::isEnabled).ifPresent(professor -> {
                        var autenticacao = new UsernamePasswordAuthenticationToken(
                                professor, null, professor.getAuthorities());
                        SecurityContextHolder.getContext().setAuthentication(autenticacao);
                    });
                }
            }
        }

        filterChain.doFilter(request, response); // sempre continua a cadeia
    }

    private String recuperarToken(HttpServletRequest request) {
        String header = request.getHeader("Authorization");
        if (header == null || !header.startsWith("Bearer ")) {
            return null;
        }
        return header.substring(7).trim(); // remove "Bearer "
    }
}