package com.ensalum.service;

import com.ensalum.database.model.RecursoSalaEntity;
import com.ensalum.database.model.SalaEntity;
import com.ensalum.database.model.ReservaEntity;
import com.ensalum.database.model.ReservaSemanalEntity;
import com.ensalum.database.model.DiaDaSemanaEnum;
import com.ensalum.database.repository.IRecursoSalaRepository;
import com.ensalum.database.repository.IReservaRepository;
import com.ensalum.database.repository.IReservaSemanalRepository;
import com.ensalum.dto.SalaDto;
import com.ensalum.dto.SalaRespostaDto;
import com.ensalum.dto.SalaBuscaRespostaDto;
import com.ensalum.exception.BadRequestException;
import com.ensalum.exception.NotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import com.ensalum.database.repository.ISalaRepository;

import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.Locale;

@Service
@RequiredArgsConstructor
public class SalaService {

    private final ISalaRepository salaRepository;
    private final IRecursoSalaRepository recursoSalaRepository;
    private final IReservaRepository reservaRepository;
    private final IReservaSemanalRepository reservaSemanalRepository;

    @Transactional(readOnly = true)
    public List<SalaRespostaDto> listarSalas(){
        return salaRepository.findAll().stream()
                .map(sala -> new SalaRespostaDto(
                        sala.getId(),
                        sala.getNome(),
                        sala.getCapacidadeMaxima(),
                        sala.getRecursos() == null ? Set.of() : sala.getRecursos().stream()
                                .map(RecursoSalaEntity::getNome)
                                .collect(java.util.stream.Collectors.toSet())
                ))
                .toList();
    }

    @Transactional(readOnly = true)
    public List<SalaBuscaRespostaDto> buscarSalas(LocalDate data, LocalTime horarioInicial,
                                                   LocalTime horarioFinal, Integer capacidadeMinima,
                                                   List<String> recursos) {
        List<ReservaEntity> reservas = reservaRepository.findAll();
        List<ReservaSemanalEntity> reservasSemanais = reservaSemanalRepository.findAll();

        Set<String> recursosNormalizados = recursos == null ? Set.of() : recursos.stream()
                .filter(r -> r != null && !r.isBlank())
                .map(r -> r.trim().toLowerCase(Locale.ROOT))
                .collect(java.util.stream.Collectors.toSet());

        return salaRepository.findAll().stream()
                .filter(sala -> capacidadeMinima == null || sala.getCapacidadeMaxima() >= capacidadeMinima)
                .filter(sala -> {
                    Set<String> nomes = sala.getRecursos() == null ? Set.of() : sala.getRecursos().stream()
                            .map(r -> r.getNome().toLowerCase(Locale.ROOT))
                            .collect(java.util.stream.Collectors.toSet());
                    return nomes.containsAll(recursosNormalizados);
                })
                .map(sala -> {
                    boolean conflitoNormal = reservas.stream().anyMatch(r ->
                            r.getSala().getId().equals(sala.getId())
                                    && r.getData().equals(data)
                                    && r.getHorarioInicial().isBefore(horarioFinal)
                                    && r.getHorarioFinal().isAfter(horarioInicial));
                    boolean conflitoSemanal = reservasSemanais.stream().anyMatch(r ->
                            r.getSala().getId().equals(sala.getId())
                                    && r.getDia().ordinal() == data.getDayOfWeek().getValue() - 1
                                    && r.getHorarioInicial().isBefore(horarioFinal)
                                    && r.getHorarioFinal().isAfter(horarioInicial));
                    Set<String> nomesRecursos = sala.getRecursos() == null ? Set.of() : sala.getRecursos().stream()
                            .map(RecursoSalaEntity::getNome)
                            .collect(java.util.stream.Collectors.toSet());
                    return new SalaBuscaRespostaDto(sala.getId(), sala.getNome(),
                            sala.getCapacidadeMaxima(), nomesRecursos, !conflitoNormal && !conflitoSemanal);
                })
                .toList();
    }

    @Transactional
    public void criarSala(SalaDto salaDto) throws BadRequestException, NotFoundException {
        String nome = salaDto.getNome().trim();
        if (nome.isEmpty()) {
            throw new BadRequestException("O nome da sala é obrigatório");
        }
        if (salaDto.getCapacidadeMaxima() == null || salaDto.getCapacidadeMaxima() <= 0) {
            throw new BadRequestException("A capacidade máxima deve ser maior que zero");
        }

        SalaEntity sala = salaRepository.findByNome(nome).orElse(null);

        if (sala != null) {
            throw new BadRequestException("Essa sala já existe");
        }

        Set<RecursoSalaEntity> recursos = new HashSet<>();

        if (salaDto.getRecursosId() != null) {
            for (Integer recursoId : salaDto.getRecursosId()){
                RecursoSalaEntity recurso = recursoSalaRepository.findById(recursoId)
                        .orElseThrow(() -> new NotFoundException("Recurso não encontrado"));

                recursos.add(recurso);
            }
        }

        sala = SalaEntity.builder()
                .nome(nome)
                .recursos(recursos)
                .capacidadeMaxima(salaDto.getCapacidadeMaxima())
                .build();

        salaRepository.save(sala);

    }

    @Transactional
    public void excluirSala(Integer id) throws NotFoundException, BadRequestException {
        SalaEntity sala = salaRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("Sala não encontrada"));

        if (reservaRepository.existsBySala_Id(id)) {
            throw new BadRequestException("Não é possível excluir esta sala porque existem reservas vinculadas a ela. Remova ou altere as reservas primeiro.");
        }

        if (reservaSemanalRepository.existsBySala_Id(id)) {
            throw new BadRequestException("Não é possível excluir esta sala porque existem reservas semanais vinculadas a ela.");
        }

        if (sala.getRecursos() != null) {
            sala.getRecursos().clear();
        }
        salaRepository.delete(sala);
    }

    @Transactional
    public void atualizarSala(Integer id, SalaDto salaDto) throws NotFoundException, BadRequestException {
        SalaEntity sala = salaRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("Sala não encontrada"));

        String nome = salaDto.getNome() == null ? "" : salaDto.getNome().trim();
        if (nome.isEmpty()) {
            throw new BadRequestException("O nome da sala é obrigatório");
        }
        if (salaDto.getCapacidadeMaxima() == null || salaDto.getCapacidadeMaxima() <= 0) {
            throw new BadRequestException("A capacidade máxima deve ser maior que zero");
        }
        SalaEntity salaComMesmoNome = salaRepository.findByNome(nome).orElse(null);
        if (salaComMesmoNome != null && !salaComMesmoNome.getId().equals(id)) {
            throw new BadRequestException("Já existe outra sala com esse nome");
        }

        Set<RecursoSalaEntity> recursos = new HashSet<>();
        if (salaDto.getRecursosId() != null) {
            for (Integer recursoId : salaDto.getRecursosId()) {
                RecursoSalaEntity recurso = recursoSalaRepository.findById(recursoId)
                        .orElseThrow(() -> new NotFoundException("Recurso não encontrado: " + recursoId));
                recursos.add(recurso);
            }
        }

        sala.setNome(nome);
        sala.setCapacidadeMaxima(salaDto.getCapacidadeMaxima());
        sala.setRecursos(recursos);
        salaRepository.save(sala);
    }
}
