package com.ensalum.dto;

import com.ensalum.database.model.FuncaoEnum;
import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public class LoginResponseDto {
    private String token;
    private String nome;
    private FuncaoEnum funcao;
}
