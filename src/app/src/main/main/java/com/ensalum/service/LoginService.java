package com.ensalum.service;

import com.ensalum.database.model.ProfessorEntity;
import com.ensalum.database.model.FuncaoEnum;
import com.ensalum.dto.LoginRequestDto;
import com.ensalum.dto.LoginResponseDto;
import com.ensalum.exception.BadRequestException;
import lombok.RequiredArgsConstructor;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class LoginService {

    private final AuthenticationManager authenticationManager;
    private final TokenService tokenService;

    public LoginResponseDto loginVisitante() {
        String token = tokenService.gerarTokenVisitante();
        return new LoginResponseDto(token, "Visitante", FuncaoEnum.VISITANTE);
    }

    public LoginResponseDto login(LoginRequestDto dto) throws BadRequestException {
        if (dto.getEmail() == null || dto.getEmail().isBlank()
                || dto.getSenha() == null || dto.getSenha().isBlank()) {
            throw new BadRequestException("Informe e-mail e senha");
        }

        var credenciais = new UsernamePasswordAuthenticationToken(dto.getEmail().trim(), dto.getSenha());

        Authentication autenticacao = authenticationManager.authenticate(credenciais);

        ProfessorEntity usuario = (ProfessorEntity) autenticacao.getPrincipal();
        String token = tokenService.gerarToken(usuario);

        return new LoginResponseDto(token, usuario.getNome(), usuario.getFuncao());
    }
}
