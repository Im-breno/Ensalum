package com.ensalum.dto;

import com.ensalum.database.model.ProfessorEntity;
import com.ensalum.database.model.SalaEntity;
import jakarta.persistence.Column;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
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

    @NotNull
    private Integer salaId;

    @NotNull
    private Integer professorId;

    @NotNull
    private LocalDate data;

    @NotNull
    private LocalTime horarioInicial;

    @NotNull
    private LocalTime horarioFinal;

    @NotBlank
    private String descricao;

}
