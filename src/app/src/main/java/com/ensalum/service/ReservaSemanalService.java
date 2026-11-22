package com.ensalum.service;

import com.ensalum.database.model.ProfessorEntity;
import com.ensalum.database.model.ReservaEntity;
import com.ensalum.database.model.ReservaSemanalEntity;
import com.ensalum.database.model.SalaEntity;
import com.ensalum.database.repository.IProfessorRepository;
import com.ensalum.database.repository.IReservaRepository;
import com.ensalum.database.repository.IReservaSemanalRepository;
import com.ensalum.database.repository.ISalaRepository;
import com.ensalum.dto.ReservaSemanalDto;
import com.ensalum.exception.BadRequestException;
import com.ensalum.exception.NotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
@RequiredArgsConstructor
public class ReservaSemanalService {

    private static final DateTimeFormatter FORMATO_DATA = DateTimeFormatter.ofPattern("dd/MM/yyyy");

    private final IReservaSemanalRepository reservaSemanalRepository;
    private final IReservaRepository reservaRepository;
    private final IProfessorRepository professorRepository;
    private final ISalaRepository salaRepository;

    @Transactional(readOnly = true)
    public List<ReservaSemanalEntity> validarEMontar(List<ReservaSemanalDto> dtos)
            throws BadRequestException, NotFoundException {
        List<ReservaSemanalEntity> resultado = new ArrayList<>();
        if (dtos == null || dtos.isEmpty()) {
            return resultado;
        }

        Map<Integer, SalaEntity> salas = new HashMap<>();
        for (ReservaSemanalDto dto : dtos) {
            if (dto == null || dto.getSalaId() == null || dto.getDia() == null
                    || dto.getHorarioInicial() == null || dto.getHorarioFinal() == null
                    || dto.getDescricao() == null || dto.getDescricao().isBlank()) {
                throw new BadRequestException("Preencha todos os campos das reservas semanais");
            }

            LocalTime inicio = dto.getHorarioInicial();
            LocalTime fim = dto.getHorarioFinal();
            if (!fim.isAfter(inicio)) {
                throw new BadRequestException("Reserva semanal de " + dto.getDia().getRotulo()
                        + ": o horário final deve ser posterior ao inicial");
            }

            SalaEntity sala = salas.get(dto.getSalaId());
            if (sala == null) {
                sala = salaRepository.findById(dto.getSalaId())
                        .orElseThrow(() -> new NotFoundException("Sala não encontrada"));
                salas.put(sala.getId(), sala);
            }

            resultado.add(ReservaSemanalEntity.builder()
                    .sala(sala)
                    .dia(dto.getDia())
                    .horarioInicial(inicio)
                    .horarioFinal(fim)
                    .descricao(dto.getDescricao().trim())
                    .build());
        }

        validarConflitos(resultado);
        return resultado;
    }

    private void validarConflitos(List<ReservaSemanalEntity> novas) throws BadRequestException {
        for (int i = 0; i < novas.size(); i++) {
            for (int j = i + 1; j < novas.size(); j++) {
                ReservaSemanalEntity a = novas.get(i);
                ReservaSemanalEntity b = novas.get(j);
                if (a.getDia() == b.getDia() && sobrepoe(a.getHorarioInicial(), a.getHorarioFinal(),
                        b.getHorarioInicial(), b.getHorarioFinal())) {
                    throw new BadRequestException("As reservas de " + a.getDia().getRotulo()
                            + " têm horários sobrepostos");
                }
            }
        }

        LocalDate hoje = LocalDate.now();
        for (ReservaSemanalEntity nova : novas) {
            Integer salaId = nova.getSala().getId();
            String descricaoConflito = nova.getSala().getNome() + " na " + nova.getDia().getRotulo()
                    + " (" + nova.getHorarioInicial() + "–" + nova.getHorarioFinal() + ")";

            boolean conflitoSemanal = reservaSemanalRepository.findBySala_Id(salaId).stream().anyMatch(existente ->
                    existente.getDia() == nova.getDia()
                            && sobrepoe(existente.getHorarioInicial(), existente.getHorarioFinal(),
                            nova.getHorarioInicial(), nova.getHorarioFinal()));
            if (conflitoSemanal) {
                throw new BadRequestException("A sala já possui uma reserva semanal em conflito: " + descricaoConflito);
            }

            for (ReservaEntity pontual : reservaRepository.findBySala_IdAndDataGreaterThanEqual(salaId, hoje)) {
                boolean mesmoDia = pontual.getData().getDayOfWeek().getValue() - 1 == nova.getDia().ordinal();
                if (mesmoDia && sobrepoe(pontual.getHorarioInicial(), pontual.getHorarioFinal(),
                        nova.getHorarioInicial(), nova.getHorarioFinal())) {
                    throw new BadRequestException("A sala já possui uma reserva em "
                            + pontual.getData().format(FORMATO_DATA) + " que conflita com: " + descricaoConflito);
                }
            }
        }
    }

    private static boolean sobrepoe(LocalTime inicioA, LocalTime fimA, LocalTime inicioB, LocalTime fimB) {
        return inicioA.isBefore(fimB) && fimA.isAfter(inicioB);
    }

    @Transactional(readOnly = true)
    public List<ReservaSemanalDto> listarDoProfessor(String email) throws NotFoundException {
        ProfessorEntity professor = professorRepository.findByEmail(email)
                .orElseThrow(() -> new NotFoundException("Professor não encontrado"));
        return reservaSemanalRepository.findByProfessor(professor).stream()
                .sorted(java.util.Comparator
                        .comparing(ReservaSemanalEntity::getDia)
                        .thenComparing(ReservaSemanalEntity::getHorarioInicial))
                .map(ReservaSemanalDto::de)
                .toList();
    }

    @Transactional(readOnly = true)
    public List<ReservaSemanalDto> listarTodas() {
        return reservaSemanalRepository.findAllByOrderByDiaAscHorarioInicialAsc().stream()
                .map(ReservaSemanalDto::de)
                .toList();
    }

    @Transactional(rollbackFor = Exception.class)
    public void salvarDoProfessor(ProfessorEntity professor, List<ReservaSemanalEntity> reservas) {
        if (reservas == null || reservas.isEmpty()) {
            return;
        }
        reservas.forEach(reserva -> reserva.setProfessor(professor));
        reservaSemanalRepository.saveAll(reservas);
    }
}
