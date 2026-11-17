package com.ensalum.dto;

import jakarta.persistence.Column;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Min;
import lombok.*;

import java.util.List;
import java.util.Set;

@NoArgsConstructor
@AllArgsConstructor
@Getter
@Setter
@Builder
public class SalaDto {

    @NotBlank(message = "O nome da sala é obrigatório")
    private String nome;

    @NotNull(message = "A capacidade máxima é obrigatória")
    @Min(value = 1, message = "A capacidade máxima deve ser maior que zero")
    private Integer capacidadeMaxima;

    private Set<Integer> recursosId;
}
