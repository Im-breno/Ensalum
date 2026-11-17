package com.ensalum.service;

import com.ensalum.database.model.FuncaoEnum;
import com.ensalum.database.model.ProfessorEntity;
import com.ensalum.database.model.ReservaSemanalEntity;
import com.ensalum.database.model.DiaDaSemanaEnum;
import com.ensalum.database.model.SalaEntity;
import com.ensalum.database.repository.ISalaRepository;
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
import java.time.LocalTime;

@Service
@RequiredArgsConstructor
public class ProfessorService {

    private final IProfessorRepository professorRepository;
    private final PasswordEncoder passwordEncoder;
    private final IReservaRepository reservaRepository;
    private final IReservaSemanalRepository reservaSemanalRepository;
    private final ISalaRepository salaRepository;

    @Transactional
    public ProfessorRespostaDto criarProfessor(ProfessorDto professorDto) throws BadRequestException, NotFoundException {
        String email = professorDto.getEmail().trim().toLowerCase();
        if (professorRepository.findByEmailIgnoreCase(email).isPresent()) {
            throw new BadRequestException("Já existe um usuário cadastrado com este e-mail");
        }

        List<ProfessorDto.ReservaSemanalDto> recorrencias = professorDto.getReservasSemanais() == null
                ? List.of() : professorDto.getReservasSemanais();
        List<ReservaSemanalEntity> reservasParaSalvar = new java.util.ArrayList<>();
        for (ProfessorDto.ReservaSemanalDto item : recorrencias) {
            if (item.getDia() == null || item.getSalaId() == null || item.getHorarioInicial() == null || item.getHorarioFinal() == null) {
                throw new BadRequestException("Preencha dia, sala, início e término de todas as reservas semanais");
            }
            DiaDaSemanaEnum dia;
            try { dia = DiaDaSemanaEnum.valueOf(item.getDia().trim().toUpperCase()); }
            catch (IllegalArgumentException ex) { throw new BadRequestException("Dia da semana inválido"); }
            LocalTime inicio = item.getHorarioInicial(), fim = item.getHorarioFinal();
            if (!fim.isAfter(inicio)) throw new BadRequestException("O término deve ser posterior ao início");
            SalaEntity sala = salaRepository.findById(item.getSalaId())
                    .orElseThrow(() -> new NotFoundException("Sala não encontrada: " + item.getSalaId()));
            boolean conflitoSala = reservasParaSalvar.stream().anyMatch(r -> r.getDia() == dia && r.getSala().getId().equals(sala.getId())
                    && r.getHorarioInicial().isBefore(fim) && r.getHorarioFinal().isAfter(inicio))
                    || reservaSemanalRepository.existeConflitoNaSala(dia, sala.getId(), inicio, fim);
            boolean conflitoComReservaPontual = reservaRepository.findAll().stream().anyMatch(r ->
                    r.getData().getDayOfWeek().getValue() - 1 == dia.ordinal()
                            && r.getSala().getId().equals(sala.getId())
                            && r.getHorarioInicial().isBefore(fim) && r.getHorarioFinal().isAfter(inicio));
            if (conflitoComReservaPontual) throw new BadRequestException("A sala já possui uma reserva pontual que conflita com essa recorrência em " + dia);
            if (conflitoSala) throw new BadRequestException("A sala " + sala.getNome() + " já possui reserva semanal nesse horário em " + dia);
            boolean conflitoProfessor = reservasParaSalvar.stream().anyMatch(r -> r.getDia() == dia
                    && r.getHorarioInicial().isBefore(fim) && r.getHorarioFinal().isAfter(inicio));
            if (conflitoProfessor) throw new BadRequestException("O professor possui horários semanais sobrepostos em " + dia);
            reservasParaSalvar.add(ReservaSemanalEntity.builder().sala(sala).dia(dia).horarioInicial(inicio)
                    .horarioFinal(fim).descricao(item.getDescricao() == null || item.getDescricao().isBlank()
                            ? "Reserva semanal" : item.getDescricao().trim()).build());
        }

        ProfessorEntity professor = ProfessorEntity.builder()
                .nome(professorDto.getNome().trim()).email(email)
                .senha(passwordEncoder.encode(professorDto.getSenha()))
                .reservas(null).isAtivo(true).funcao(FuncaoEnum.PROFESSOR).build();
        professor = professorRepository.save(professor);
        for (ReservaSemanalEntity reserva : reservasParaSalvar) reserva.setProfessor(professor);
        reservaSemanalRepository.saveAll(reservasParaSalvar);
        return ProfessorRespostaDto.de(professor);
    }

    @Transactional
    public ProfessorRespostaDto alternarStatusProfessor(Integer id) throws NotFoundException {
        ProfessorEntity professor = buscarProfessorPorId(id);

        if (professor.isAtivo()) {
            // Ao desativar, remove reservas pontuais e recorrentes do professor.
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
