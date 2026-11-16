package com.ensalum.service;

import com.ensalum.database.model.ProfessorEntity;
import com.ensalum.database.repository.IProfessorRepository;
import com.ensalum.dto.LoginRequestDto;
import com.ensalum.dto.LoginResponseDto;
import com.ensalum.dto.ProfessorDto;
import com.ensalum.exception.BadRequestException;
import lombok.RequiredArgsConstructor;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.stereotype.Service;
import java.util.List;

@Service
@RequiredArgsConstructor
public class LoginService {

    private final AuthenticationManager authenticationManager;
    private final TokenService tokenService;

    public LoginResponseDto login(LoginRequestDto dto) {
        var credenciais = new UsernamePasswordAuthenticationToken(dto.getEmail(), dto.getSenha());

        Authentication autenticacao = authenticationManager.authenticate(credenciais);

        ProfessorEntity professor = (ProfessorEntity) autenticacao.getPrincipal();
        String token = tokenService.gerarToken(professor);

        return new LoginResponseDto(token);
    }
}
