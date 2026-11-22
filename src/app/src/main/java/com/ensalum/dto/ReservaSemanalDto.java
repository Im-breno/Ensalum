package com.ensalum.dto;

import com.ensalum.database.model.DiaDaSemanaEnum;
import com.ensalum.database.model.ReservaSemanalEntity;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.*;

import java.time.LocalTime;

@NoArgsConstructor
@AllArgsConstructor
@Getter
@Setter
@Builder
public class ReservaSemanalDto {
    private Integer id;

    @NotNull(message = "Selecione a sala de todas as reservas semanais")
    private Integer salaId;
    private String salaNome;

    private Integer professorId;
    private String professorNome;

    @NotNull(message = "Informe o dia da semana de todas as reservas semanais")
    private DiaDaSemanaEnum dia;

    @NotNull(message = "Informe o horário inicial de todas as reservas semanais")
    private LocalTime horarioInicial;

    @NotNull(message = "Informe o horário final de todas as reservas semanais")
    private LocalTime horarioFinal;

    @NotBlank(message = "Informe a descrição de todas as reservas semanais")
    @Size(max = 255, message = "A descrição da reserva semanal deve ter no máximo 255 caracteres")
    private String descricao;

    public static ReservaSemanalDto de(ReservaSemanalEntity reserva) {
        return ReservaSemanalDto.builder()
                .id(reserva.getId())
                .salaId(reserva.getSala().getId())
                .salaNome(reserva.getSala().getNome())
                .professorId(reserva.getProfessor().getId())
                .professorNome(reserva.getProfessor().getNome())
                .dia(reserva.getDia())
                .horarioInicial(reserva.getHorarioInicial())
                .horarioFinal(reserva.getHorarioFinal())
                .descricao(reserva.getDescricao())
                .build();
    }
}
