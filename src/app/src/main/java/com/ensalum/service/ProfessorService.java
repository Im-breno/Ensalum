package com.ensalum.service;

import com.ensalum.database.model.FuncaoEnum;
import com.ensalum.database.model.ProfessorEntity;
import com.ensalum.database.model.ReservaSemanalEntity;
import com.ensalum.database.repository.IProfessorRepository;
import com.ensalum.database.repository.IReservaRepository;
import com.ensalum.database.repository.IReservaSemanalRepository;
import com.ensalum.dto.ProfessorDto;
import com.ensalum.dto.ProfessorRespostaDto;
import com.ensalum.exception.BadRequestException;
import com.ensalum.exception.NotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class ProfessorService {

    private final IProfessorRepository professorRepository;
    private final PasswordEncoder passwordEncoder;
    private final IReservaRepository reservaRepository;
    private final IReservaSemanalRepository reservaSemanalRepository;
    private final ReservaSemanalService reservaSemanalService;

    @Transactional(rollbackFor = Exception.class)
    public ProfessorRespostaDto criarProfessor(ProfessorDto professorDto) throws BadRequestException, NotFoundException {
        String email = professorDto.getEmail().trim().toLowerCase();
        if (professorRepository.findByEmailIgnoreCase(email).isPresent()) {
            throw new BadRequestException("Já existe um usuário cadastrado com este e-mail");
        }

        List<ReservaSemanalEntity> reservasSemanais =
                reservaSemanalService.validarEMontar(professorDto.getReservasSemanais());

        ProfessorEntity professor = ProfessorEntity.builder()
                .nome(professorDto.getNome().trim())
                .email(email)
                .senha(passwordEncoder.encode(professorDto.getSenha()))
                .reservas(null)
                .isAtivo(true)
                .funcao(FuncaoEnum.PROFESSOR)
                .build();

        ProfessorEntity salvo = professorRepository.save(professor);
        reservaSemanalService.salvarDoProfessor(salvo, reservasSemanais);

        return ProfessorRespostaDto.de(salvo);
    }

    @Transactional
    public ProfessorRespostaDto alternarStatusProfessor(Integer id) throws NotFoundException {
        ProfessorEntity professor = buscarProfessorPorId(id);

        if (professor.isAtivo()) {
            reservaRepository.deleteByProfessor(professor);
            reservaSemanalRepository.deleteByProfessor(professor);
            professor.setAtivo(false);
        } else {
            professor.setAtivo(true);
        }

        return ProfessorRespostaDto.de(professorRepository.save(professor));
    }

    public List<ProfessorRespostaDto> listarProfessores() {
        return professorRepository.findAll().stream()
                .filter(professor -> professor.getFuncao() == FuncaoEnum.PROFESSOR)
                .map(ProfessorRespostaDto::de)
                .toList();
    }

    public ProfessorEntity buscarProfessorPorId(Integer id) throws NotFoundException {
        return professorRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("Professor não encontrado"));
    }
}
