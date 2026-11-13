package com.ensalum.controller;


import com.ensalum.database.model.RecursoSalaEntity;
import com.ensalum.dto.RecursoSalaDto;
import com.ensalum.exception.BadRequestException;
import com.ensalum.service.RecursoSalaService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/recursos")
@RequiredArgsConstructor
@Validated
public class RecursoSalaController {

    private final RecursoSalaService recursoSalaService;

    @GetMapping
    @ResponseStatus(HttpStatus.OK)
    public List<RecursoSalaEntity> listarRecursos() {
        return  recursoSalaService.listarRecursosSala();
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public void criarRecurso(@Valid @RequestBody RecursoSalaDto recursoSalaDto) throws BadRequestException {
        recursoSalaService.criarRecursoSala(recursoSalaDto);
    }

}
