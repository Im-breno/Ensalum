package com.ensalum.dto;

import java.util.Set;

public record SalaRespostaDto(
        Integer id,
        String nome,
        Integer capacidadeMaxima,
        Set<String> recursos
) {}
