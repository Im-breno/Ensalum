package com.ensalum.service;

import com.ensalum.database.model.ProfessorEntity;
import com.ensalum.database.model.ReservaEntity;
import com.ensalum.database.model.SalaEntity;
import com.ensalum.database.repository.IProfessorRepository;
import com.ensalum.database.repository.IReservaRepository;
import com.ensalum.database.repository.IReservaSemanalRepository;
import com.ensalum.database.model.ReservaSemanalEntity;
import com.ensalum.database.repository.ISalaRepository;
import com.ensalum.dto.ReservaDto;
import com.ensalum.exception.BadRequestException;
import com.ensalum.exception.NotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;

@Service
@RequiredArgsConstructor
public class ReservaService {
    private final IReservaRepository reservaRepository;
    private final IReservaSemanalRepository reservaSemanalRepository;
    private final IProfessorRepository professorRepository;
    private final ISalaRepository salaRepository;

    private ReservaDto converter(ReservaEntity reserva) {
        return ReservaDto.builder()
                .id(reserva.getId())
                .salaId(reserva.getSala().getId())
                .salaNome(reserva.getSala().getNome())
                .professorId(reserva.getProfessor().getId())
                .professorNome(reserva.getProfessor().getNome())
                .data(reserva.getData())
                .horarioInicial(reserva.getHorarioInicial())
                .horarioFinal(reserva.getHorarioFinal())
                .descricao(reserva.getDescricao())
                .build();
    }

    @Transactional(readOnly = true)
    public List<ReservaDto> listarReservas() {
        return reservaRepository.findAllByOrderByDataDescHorarioInicialDesc().stream()
                .map(this::converter).toList();
    }

    @Transactional(readOnly = true)
    public List<ReservaDto> listarReservasProfessor(String email) throws NotFoundException {
        ProfessorEntity professor = professorRepository.findByEmail(email)
                .orElseThrow(() -> new NotFoundException("Professor não encontrado"));
        return reservaRepository.findByProfessor(professor).stream().map(this::converter).toList();
    }

    @Transactional(readOnly = true)
    public List<ReservaDto> listarReservasProfessorHoje(String email) throws NotFoundException {
        ProfessorEntity professor = professorRepository.findByEmail(email)
                .orElseThrow(() -> new NotFoundException("Professor não encontrado"));
        LocalDate hoje = LocalDate.now();
        int diaDaSemana = hoje.getDayOfWeek().getValue() - 1;

        List<ReservaDto> reservasHoje = reservaRepository.findByProfessor(professor).stream()
                .filter(reserva -> hoje.equals(reserva.getData()))
                .map(this::converter)
                .collect(java.util.stream.Collectors.toCollection(java.util.ArrayList::new));

        reservaSemanalRepository.findByProfessor(professor).stream()
                .filter(reserva -> reserva.getDia().ordinal() == diaDaSemana)
                .map(reserva -> ReservaDto.builder()
                        .id(reserva.getId())
                        .salaId(reserva.getSala().getId())
                        .salaNome(reserva.getSala().getNome())
                        .professorId(professor.getId())
                        .professorNome(professor.getNome())
                        .data(hoje)
                        .horarioInicial(reserva.getHorarioInicial())
                        .horarioFinal(reserva.getHorarioFinal())
                        .descricao(reserva.getDescricao())
                        .build())
                .forEach(reservasHoje::add);

        return reservasHoje.stream()
                .sorted(java.util.Comparator.comparing(ReservaDto::getHorarioInicial))
                .toList();
    }

    @Transactional
    public ReservaDto criarReserva(ReservaDto dto, String email) throws BadRequestException, NotFoundException {
        ProfessorEntity professor = professorRepository.findByEmail(email)
                .orElseThrow(() -> new NotFoundException("Professor não encontrado"));
        SalaEntity sala = salaRepository.findById(dto.getSalaId())
                .orElseThrow(() -> new NotFoundException("Sala não encontrada"));

        LocalDate hoje = LocalDate.now();
        if (dto.getData().isBefore(hoje)) {
            throw new BadRequestException("Não é possível reservar uma data passada");
        }
        if (dto.getData().isEqual(hoje) && dto.getHorarioInicial().isBefore(LocalTime.now())) {
            throw new BadRequestException("Não é possível reservar um horário que já passou no dia atual");
        }
        if (dto.getData().isAfter(hoje.plusYears(1))) {
            throw new BadRequestException("Não é possível reservar com mais de um ano de antecedência");
        }
        LocalTime inicio = dto.getHorarioInicial();
        LocalTime fim = dto.getHorarioFinal();
        if (!fim.isAfter(inicio)) {
            throw new BadRequestException("O horário final deve ser posterior ao inicial");
        }
        if (reservaRepository.existeConflitoNaSala(sala.getId(), dto.getData(), inicio, fim)) {
            throw new BadRequestException("A sala já possui uma reserva nesse intervalo de horário");
        }
        int diaDaSemana = dto.getData().getDayOfWeek().getValue() - 1;
        boolean conflitoSemanal = reservaSemanalRepository.findBySala_Id(sala.getId()).stream().anyMatch(semanal ->
                semanal.getDia().ordinal() == diaDaSemana
                        && semanal.getHorarioInicial().isBefore(fim)
                        && semanal.getHorarioFinal().isAfter(inicio));
        if (conflitoSemanal) {
            throw new BadRequestException("A sala já possui uma reserva semanal fixa nesse dia e horário");
        }

        ReservaEntity reserva = ReservaEntity.builder()
                .sala(sala)
                .professor(professor)
                .data(dto.getData())
                .horarioInicial(inicio)
                .horarioFinal(fim)
                .descricao(dto.getDescricao().trim())
                .build();
        return converter(reservaRepository.save(reserva));
    }

    @Transactional
    public void deletarReserva(Integer id, String emailProfessor) throws NotFoundException {
        ReservaEntity reserva = reservaRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("Reserva não encontrada"));

        if (!reserva.getProfessor().getEmail().equals(emailProfessor)) {
            throw new NotFoundException("Reserva não encontrada");
        }

        reservaRepository.delete(reserva);
    }
}
