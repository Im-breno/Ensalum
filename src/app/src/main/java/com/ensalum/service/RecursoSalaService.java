package com.ensalum.service;


import com.ensalum.database.model.RecursoSalaEntity;
import com.ensalum.database.repository.IRecursoSalaRepository;
import com.ensalum.database.repository.ISalaRepository;
import com.ensalum.dto.RecursoSalaDto;
import com.ensalum.dto.RecursoSalaRespostaDto;
import com.ensalum.exception.BadRequestException;
import com.ensalum.exception.NotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.HashSet;

import java.util.List;

@Service
@RequiredArgsConstructor
public class RecursoSalaService {

    private final IRecursoSalaRepository recursoSalaRepository;
    private final ISalaRepository salaRepository;

    @Transactional(readOnly = true)
    public List<RecursoSalaRespostaDto> listarRecursos() {
        var salas = salaRepository.findAll();
        return recursoSalaRepository.findAll().stream()
                .map(recurso -> new RecursoSalaRespostaDto(
                        recurso.getId(), recurso.getNome(),
                        salas.stream().filter(sala -> sala.getRecursos() != null
                                && sala.getRecursos().stream().anyMatch(r -> r.getId().equals(recurso.getId())))
                                .count()))
                .toList();
    }

    @Transactional
    public void criarRecurso(RecursoSalaDto recursoSalaDto) throws BadRequestException, NotFoundException {
        String nome = recursoSalaDto.getNome().trim();
        RecursoSalaEntity recurso = recursoSalaRepository.findByNomeIgnoreCase(nome)
                .orElse(null);

        if (recurso != null) {
            throw new BadRequestException("Esse recurso já existe");
        }

        recurso = RecursoSalaEntity.builder()
                .nome(nome)
                .build();

        recursoSalaRepository.save(recurso);

        // A associação é controlada pelo lado de SalaEntity (ManyToMany).
        if (recursoSalaDto.getSalasId() != null) {
            for (Integer salaId : recursoSalaDto.getSalasId()) {
                var sala = salaRepository.findById(salaId)
                        .orElseThrow(() -> new NotFoundException("Sala não encontrada: " + salaId));
                if (sala.getRecursos() == null) {
                    sala.setRecursos(new HashSet<>());
                }
                sala.getRecursos().add(recurso);
                salaRepository.save(sala);
            }
        }
    }

    @Transactional
    public void deletarRecurso(Integer id) throws NotFoundException {
        RecursoSalaEntity recurso = recursoSalaRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("Recurso não encontrado"));

        // Remove primeiro todas as associações na tabela sala_recurso.
        salaRepository.findAll().forEach(sala -> {
            if (sala.getRecursos() != null) {
                sala.getRecursos().removeIf(r -> r.getId().equals(id));
            }
        });
        recursoSalaRepository.delete(recurso);
    }

    public void atualizarRercurso(Integer id, RecursoSalaDto recursoSalaDto) throws NotFoundException {
        RecursoSalaEntity recurso = recursoSalaRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("Recurso não encontrado"));

        recurso.setNome(recursoSalaDto.getNome());

        recursoSalaRepository.save(recurso);
    }

}
