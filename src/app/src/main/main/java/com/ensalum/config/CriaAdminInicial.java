package com.ensalum.config;

import com.ensalum.database.model.ProfessorEntity;
import com.ensalum.database.model.FuncaoEnum;
import com.ensalum.database.repository.IProfessorRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class CriaAdminInicial implements CommandLineRunner {

    private final IProfessorRepository professorRepository;
    private final PasswordEncoder passwordEncoder;

    @Value("${admin.email:admin@ensalum.com}")
    private String adminEmail;

    @Value("${admin.senha:trocar-em-producao}")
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