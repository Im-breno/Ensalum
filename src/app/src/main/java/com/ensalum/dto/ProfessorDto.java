package com.ensalum.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.*;
import java.time.LocalTime;
import java.util.List;

@Getter @Setter @Builder @AllArgsConstructor @NoArgsConstructor
public class ProfessorDto {
    @NotBlank(message = "O nome é obrigatório")
    @Size(max = 150, message = "O nome deve ter no máximo 150 caracteres")
    private String nome;
    @NotBlank(message = "O e-mail é obrigatório")
    @Email(message = "Informe um e-mail válido")
    @Size(max = 180, message = "O e-mail deve ter no máximo 180 caracteres")
    private String email;
    @NotBlank(message = "A senha é obrigatória")
    @Size(min = 8, max = 72, message = "A senha deve ter entre 8 e 72 caracteres")
    private String senha;
    @Builder.Default
    private List<ReservaSemanalDto> reservasSemanais = List.of();

    @Getter @Setter @NoArgsConstructor @AllArgsConstructor
    public static class ReservaSemanalDto {
        private String dia;
        private Integer salaId;
        private LocalTime horarioInicial;
        private LocalTime horarioFinal;
        private String descricao;
    }
}
