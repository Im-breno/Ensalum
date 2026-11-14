package com.ensalum.service;


import com.ensalum.database.model.RecursoSalaEntity;
import com.ensalum.database.repository.IRecursoSalaRepository;
import com.ensalum.database.repository.ISalaRepository;
import com.ensalum.dto.RecursoSalaDto;
import com.ensalum.exception.BadRequestException;
import com.ensalum.exception.NotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class RecursoSalaService {

    private final IRecursoSalaRepository recursoSalaRepository;
    private final ISalaRepository salaRepository;

    public List<RecursoSalaEntity> listarRecursos() {
        return recursoSalaRepository.findAll();
    }

    public void criarRecurso(RecursoSalaDto recursoSalaDto) throws BadRequestException {
        RecursoSalaEntity recurso = recursoSalaRepository.findByNome(recursoSalaDto.getNome())
                .orElse(null);

        if (recurso != null) {
            throw new BadRequestException("Esse recurso já existe");
        }

        recurso = RecursoSalaEntity.builder()
                .nome(recursoSalaDto.getNome())
                .build();

        recursoSalaRepository.save(recurso);
    }

    public void deletarRecurso(Integer id) throws NotFoundException {
        RecursoSalaEntity recurso = recursoSalaRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("Recurso não encontrado"));

        salaRepository.findAll().forEach(sala -> sala.getRecursos().remove(recurso));

        recursoSalaRepository.delete(recurso);
    }

    public void atualizarRercurso(Integer id, RecursoSalaDto recursoSalaDto) throws NotFoundException {
        RecursoSalaEntity recurso = recursoSalaRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("Recurso não encontrado"));

        recurso.setNome(recursoSalaDto.getNome());

        recursoSalaRepository.save(recurso);
    }

}
