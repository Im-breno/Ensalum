package com.ensalum.controller;


import com.ensalum.database.model.SalaEntity;
import com.ensalum.exception.BadRequestException;
import com.ensalum.exception.NotFoundException;
import com.ensalum.service.SalaService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import com.ensalum.dto.SalaDto;

import java.util.List;

@RestController
@RequestMapping("/salas")
@RequiredArgsConstructor
@Validated
public class SalaController {

    private final SalaService salaService;

    @GetMapping
    @ResponseStatus(HttpStatus.OK)
    public List<SalaEntity> listarSalas() {
        return salaService.listarSalas();
    }

    @PostMapping("/criar")
    @ResponseStatus(HttpStatus.CREATED)
    public void criarSala(@RequestBody @Valid SalaDto salaDto) throws BadRequestException, NotFoundException {
        salaService.criarSala(salaDto);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void excluirSala(@PathVariable Integer id) throws NotFoundException {
        salaService.excluirSala(id);
    }

    @PutMapping("/{id}")
    @ResponseStatus(HttpStatus.OK)
    public void atualizarSala(@PathVariable Integer id, @RequestBody @Valid SalaDto salaDto) throws NotFoundException {
        salaService.atualizarSala(id, salaDto);
    }


}
