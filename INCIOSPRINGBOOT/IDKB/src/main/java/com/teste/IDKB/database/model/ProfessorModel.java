package com.teste.IDKB.database.model;
import lombok.Builder;
import lombok.Data;

@Builder
@Data
public class ProfessorModel {
    private String nome;
    private int id;
}
