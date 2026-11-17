package com.ensalum.dto;

import java.util.Set;

public record SalaBuscaRespostaDto(
        Integer id,
        String nome,
        Integer capacidadeMaxima,
        Set<String> recursos,
        boolean disponivel
) {}
