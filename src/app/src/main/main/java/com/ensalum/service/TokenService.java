package com.ensalum.service;

import com.auth0.jwt.JWT;
import com.auth0.jwt.algorithms.Algorithm;
import com.auth0.jwt.exceptions.JWTCreationException;
import com.auth0.jwt.exceptions.JWTVerificationException;
import com.ensalum.database.model.ProfessorEntity;
import com.ensalum.database.model.FuncaoEnum;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.time.Instant;

@Service
public class TokenService {

    @Value("${api.security.token.secret}")
    private String secret;

    @Value("${api.security.token.expiracao-horas}")
    private long expiracaoHoras;

    private static final String EMISSOR = "ensalum-api";

    public String gerarToken(ProfessorEntity professor) {
        try {
            Algorithm algoritmo = Algorithm.HMAC256(secret);
            return JWT.create()
                    .withIssuer(EMISSOR)
                    .withSubject(professor.getEmail())
                    .withClaim("funcao", professor.getFuncao().name())
                    .withExpiresAt(dataExpiracao())
                    .sign(algoritmo);
        } catch (JWTCreationException e) {
            throw new RuntimeException("Erro ao gerar token", e);
        }
    }

    public String gerarTokenVisitante() {
        try {
            Algorithm algoritmo = Algorithm.HMAC256(secret);
            return JWT.create()
                    .withIssuer(EMISSOR)
                    .withSubject("visitante")
                    .withClaim("funcao", FuncaoEnum.VISITANTE.name())
                    .withExpiresAt(dataExpiracao())
                    .sign(algoritmo);
        } catch (JWTCreationException e) {
            throw new RuntimeException("Erro ao gerar token de visitante", e);
        }
    }

    public String validarFuncao(String token) {
        try {
            Algorithm algoritmo = Algorithm.HMAC256(secret);
            return JWT.require(algoritmo).withIssuer(EMISSOR).build()
                    .verify(token).getClaim("funcao").asString();
        } catch (JWTVerificationException e) {
            return null;
        }
    }

    public String validarToken(String token) {
        try {
            Algorithm algoritmo = Algorithm.HMAC256(secret);
            return JWT.require(algoritmo)
                    .withIssuer(EMISSOR)
                    .build()
                    .verify(token)
                    .getSubject();
        } catch (JWTVerificationException e) {
            return null; // token inválido, adulterado ou expirado
        }
    }

    private Instant dataExpiracao() {
        return Instant.now().plusSeconds(expiracaoHoras * 3600);
    }
}