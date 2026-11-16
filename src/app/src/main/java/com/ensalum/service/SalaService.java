package com.ensalum.service;

import com.ensalum.database.model.RecursoSalaEntity;
import com.ensalum.database.model.SalaEntity;
import com.ensalum.database.repository.IRecursoSalaRepository;
import com.ensalum.dto.SalaDto;
import com.ensalum.exception.BadRequestException;
import com.ensalum.exception.NotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import com.ensalum.database.repository.ISalaRepository;

import java.util.HashSet;
import java.util.List;
import java.util.Set;

@Service
@RequiredArgsConstructor
public class SalaService {

    private final ISalaRepository salaRepository;
    private final IRecursoSalaRepository recursoSalaRepository;

    public List<SalaEntity> listarSalas(){
        return salaRepository.findAll();
    }

    public void criarSala(SalaDto salaDto) throws BadRequestException, NotFoundException {
        SalaEntity sala = salaRepository.findByNome(salaDto.getNome())
                .orElse(null);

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
                .nome(salaDto.getNome())
                .recursos(recursos)
                .capacidadeMaxima(salaDto.getCapacidadeMaxima())
                .build();

        salaRepository.save(sala);

    }

    public void excluirSala(Integer id) throws NotFoundException {
        SalaEntity sala = salaRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("Sala não encontrada"));

        salaRepository.delete(sala);
    }

    public void atualizarSala(Integer id, SalaDto salaDto) throws NotFoundException {
        SalaEntity sala = salaRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("Sala não encontrada"));

        sala.setNome(salaDto.getNome());
        sala.setCapacidadeMaxima(salaDto.getCapacidadeMaxima());

        Set<RecursoSalaEntity> recursos = new HashSet<>();

        for (Integer recursoId : salaDto.getRecursosId()){
            RecursoSalaEntity recurso = recursoSalaRepository.findById(recursoId)
                    .orElseThrow(() -> new NotFoundException("Recurso não encontrado"));

            recursos.add(recurso);
        }

        sala.setRecursos(recursos);

        salaRepository.save(sala);
    }
}
