package com.ensalum.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import com.ensalum.database.model.FuncaoEnum;
import com.ensalum.database.model.ProfessorEntity;
import com.ensalum.database.repository.IProfessorRepository;

import lombok.RequiredArgsConstructor;

@Component
@RequiredArgsConstructor
public class CriaAdminInicial implements CommandLineRunner {

    private final IProfessorRepository professorRepository;
    private final PasswordEncoder passwordEncoder;

    @Value("${api.admin.email}")
    private String adminEmail;

    @Value("${api.admin.senha}")
    private String adminSenha;

    @Override
    public void run(String... args) {
        if (professorRepository.findByEmail(adminEmail).isPresent()) {
            return;
        }

        ProfessorEntity admin = ProfessorEntity.builder()
                .nome("Administrador")
                .email(adminEmail)
                .senha(passwordEncoder.encode(adminSenha))
                .funcao(FuncaoEnum.ADMIN)
                .isAtivo(true)
                .build();

        professorRepository.save(admin);
    }
}