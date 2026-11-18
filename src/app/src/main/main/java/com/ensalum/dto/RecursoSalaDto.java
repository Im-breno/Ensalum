package com.ensalum.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.*;
import java.util.Set;

@NoArgsConstructor
@AllArgsConstructor
@Getter
@Setter
@Builder
public class RecursoSalaDto {

    @NotBlank
    private String nome;

    private Set<Integer> salasId;

}
