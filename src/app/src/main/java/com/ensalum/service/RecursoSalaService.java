package com.ensalum.service;


import com.ensalum.database.model.RecursoSalaEntity;
import com.ensalum.database.repository.IRecursoSalaRepository;
import com.ensalum.dto.RecursoSalaDto;
import com.ensalum.exception.BadRequestException;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class RecursoSalaService {

    private final IRecursoSalaRepository recursoSalaRepository;

    public List<RecursoSalaEntity> listarRecursosSala() {
        return recursoSalaRepository.findAll();
    }

    public void criarRecursoSala(RecursoSalaDto recursoSalaDto) throws BadRequestException {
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


}
