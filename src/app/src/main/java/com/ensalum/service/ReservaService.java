package com.ensalum.service;


import com.ensalum.database.model.ProfessorEntity;
import com.ensalum.database.model.RecursoSalaEntity;
import com.ensalum.database.model.ReservaEntity;
import com.ensalum.database.repository.IProfessorRepository;
import com.ensalum.database.repository.IRecursoSalaRepository;
import com.ensalum.database.repository.IReservaRepository;
import com.ensalum.database.repository.ISalaRepository;
import com.ensalum.dto.RecursoSalaDto;
import com.ensalum.dto.ReservaDto;
import com.ensalum.exception.BadRequestException;
import com.ensalum.exception.NotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.Set;

@Service
@RequiredArgsConstructor
public class ReservaService {
    private final IReservaRepository reservaRepository;
    private final IProfessorRepository professorRepository;
    private final ISalaRepository salaRepository;

    public List<ReservaDto> listarReservas() throws NotFoundException {
        List<ReservaEntity> reservasEntity = reservaRepository.findAll();

        if (reservasEntity == null) {
            throw new NotFoundException("Não há reservas no banco");
        }

        List<ReservaDto> reservasDto = new ArrayList<ReservaDto>();

        for (ReservaEntity reserva : reservasEntity) {
            reservasDto.add(ReservaDto.builder()
                    .professorId(reserva.getProfessor().getId())
                    .horarioFinal(reserva.getHorarioFinal())
                    .horarioInicial(reserva.getHorarioInicial())
                    .salaId(reserva.getSala().getId())
                    .descricao(reserva.getDescricao())
                            .data(reserva.getData())
                    .build());
        }

        return reservasDto;

    }

    public void criarReserva(ReservaDto ReservaDto) throws BadRequestException {
        ReservaEntity reserva = reservaRepository.findByDataAndHorarioInicialAndSalaId(ReservaDto.getData(), ReservaDto.getHorarioInicial(), ReservaDto.getSalaId())
                .orElse(null);

        if (reserva != null) {
            throw new BadRequestException("Essa reserva já existe");
        }

        reserva = ReservaEntity.builder()
                .sala(salaRepository.findById(ReservaDto.getSalaId()).get())
                .professor(professorRepository.findById((ReservaDto.getProfessorId())).get())
                .data(ReservaDto.getData())
                .horarioInicial(ReservaDto.getHorarioInicial())
                .horarioFinal(ReservaDto.getHorarioFinal())
                .descricao(ReservaDto.getDescricao())
                .build();

        Set<ReservaEntity> reservas = reserva.getProfessor().getReservas();
        reservas.add(reserva);
        reserva.getProfessor().setReservas(reservas);

        reservaRepository.save(reserva);
    }

    public void deletarReserva(Integer id) throws NotFoundException {
        ReservaEntity reserva = reservaRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("Reserva não encontrada"));

        reservaRepository.delete(reserva);
    }

    public List<ReservaDto> listarReservasProfessor(Integer id) throws NotFoundException {
        ProfessorEntity professor = professorRepository.findById(id).orElse(null);
        if (professor == null) {
            throw new NotFoundException("Professor não encontrado");
        }

        List<ReservaEntity> reservas = reservaRepository.findByProfessor(professor);
        List<ReservaDto> reservasDto = new ArrayList<ReservaDto>();

        for (ReservaEntity reserva : reservas) {
            reservasDto.add(ReservaDto.builder()
                    .professorId(reserva.getProfessor().getId())
                    .horarioFinal(reserva.getHorarioFinal())
                    .horarioInicial(reserva.getHorarioInicial())
                    .salaId(reserva.getSala().getId())
                            .data(reserva.getData())
                    .descricao(reserva.getDescricao())
                    .build());
        }

        return reservasDto;

    }
}