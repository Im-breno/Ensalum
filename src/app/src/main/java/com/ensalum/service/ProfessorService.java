package com.ensalum.service;


import com.ensalum.database.model.FuncaoEnum;
import com.ensalum.database.model.ProfessorEntity;
import com.ensalum.database.model.ReservaEntity;
import com.ensalum.database.repository.IProfessorRepository;
import com.ensalum.dto.ProfessorDto;
import com.ensalum.exception.BadRequestException;
import com.ensalum.exception.NotFoundException;
import lombok.RequiredArgsConstructor;
import org.aspectj.weaver.ast.Not;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.HashSet;
import java.util.List;
import java.util.Optional;
import java.util.Set;

@Service
@RequiredArgsConstructor
public class ProfessorService {

    private final IProfessorRepository professorRepository;
    private final PasswordEncoder passwordEncoder;

    public List<ProfessorEntity> findAll() {
        return professorRepository.findAll();
    }


    // cria
    public void criarProfessor(ProfessorDto professorDto) throws BadRequestException {
        ProfessorEntity professor = professorRepository.findByEmail(professorDto.getEmail()).orElse(null);

        if (professor != null){
            throw new BadRequestException("Professor já existe");
        }

        professor = ProfessorEntity.builder()
                .email(professorDto.getEmail())
                .nome(professorDto.getNome())
                .senha(passwordEncoder.encode(professorDto.getSenha()))
                .reservas(null)
                .isAtivo(true)
                .funcao(FuncaoEnum.PROFESSOR)
                .build();
        professorRepository.save(professor);
    }

    //delete
    public void desativarProfessor(Integer id) throws NotFoundException, BadRequestException { //throws exceção

        ProfessorEntity professor = buscarProfessorPorId(id);

        if (!professor.isAtivo()) {
           throw new BadRequestException("Professor já está inativo");
        }

        professor.setAtivo(false);
        professorRepository.save(professor);

    }

    //get
    public List<ProfessorEntity> listarProfessores() {
        return professorRepository.findAll();
    }

    public ProfessorEntity buscarProfessorPorId(Integer id) throws NotFoundException {
        return professorRepository.findById(id).orElseThrow(() -> new NotFoundException("Professor não encontrado"));
    }

}
