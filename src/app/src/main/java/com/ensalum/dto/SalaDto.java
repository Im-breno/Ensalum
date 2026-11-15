package com.ensalum.dto;

import jakarta.persistence.Column;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.*;

import java.util.List;
import java.util.Set;

@NoArgsConstructor
@AllArgsConstructor
@Getter
@Setter
@Builder
public class SalaDto {

    @NotBlank
    private String nome;

    @NotNull
    private Integer capacidadeMaxima;

    private Set<Integer> recursosId;
}
