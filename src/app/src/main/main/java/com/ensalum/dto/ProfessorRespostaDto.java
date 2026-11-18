package com.ensalum.dto;

import com.ensalum.database.model.ProfessorEntity;

public record ProfessorRespostaDto(Integer id, String nome, String email, boolean ativo) {
    public static ProfessorRespostaDto de(ProfessorEntity professor) {
        return new ProfessorRespostaDto(
                professor.getId(), professor.getNome(), professor.getEmail(), professor.isAtivo());
    }
}
