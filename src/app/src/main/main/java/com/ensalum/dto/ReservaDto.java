package com.ensalum.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.*;

import java.time.LocalDate;
import java.time.LocalTime;

@NoArgsConstructor
@AllArgsConstructor
@Getter
@Setter
@Builder
public class ReservaDto {
    private Integer id;
    @NotNull(message = "Selecione uma sala")
    private Integer salaId;
    private String salaNome;
    private Integer professorId;
    private String professorNome;
    @NotNull(message = "Informe a data da reserva")
    private LocalDate data;
    @NotNull(message = "Informe o horário inicial")
    private LocalTime horarioInicial;
    @NotNull(message = "Informe o horário final")
    private LocalTime horarioFinal;
    @NotBlank(message = "Informe a descrição da reserva")
    private String descricao;
}
