package com.ensalum.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.*;

@NoArgsConstructor
@AllArgsConstructor
@Getter
@Setter
@Builder
public class RecursoSalaDto {

    @NotBlank
    private String nome;

}
