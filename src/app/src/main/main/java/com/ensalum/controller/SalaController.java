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
import com.ensalum.dto.SalaOpcaoDto;
import com.ensalum.dto.SalaRespostaDto;

import java.util.List;
import java.time.LocalDate;
import java.time.LocalTime;

@RestController
@RequestMapping("/salas")
@RequiredArgsConstructor
@Validated
public class SalaController {

    private final SalaService salaService;

    @GetMapping("/opcoes")
    @ResponseStatus(HttpStatus.OK)
    public List<SalaOpcaoDto> listarOpcoesSalas() {
        return salaService.listarSalas().stream()
                .map(sala -> new SalaOpcaoDto(sala.id(), sala.nome()))
                .toList();
    }

    @GetMapping
    @ResponseStatus(HttpStatus.OK)
    public List<SalaRespostaDto> listarSalas() {
        return salaService.listarSalas();
    }

    @GetMapping("/busca")
    @ResponseStatus(HttpStatus.OK)
    public List<com.ensalum.dto.SalaBuscaRespostaDto> buscarSalas(
            @RequestParam LocalDate data,
            @RequestParam LocalTime horarioInicial,
            @RequestParam LocalTime horarioFinal,
            @RequestParam(required = false) Integer capacidadeMinima,
            @RequestParam(required = false) List<String> recursos) {
        return salaService.buscarSalas(data, horarioInicial, horarioFinal, capacidadeMinima, recursos);
    }

    @PostMapping("/criar")
    @ResponseStatus(HttpStatus.CREATED)
    public void criarSala(@RequestBody @Valid SalaDto salaDto) throws BadRequestException, NotFoundException {
        salaService.criarSala(salaDto);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void excluirSala(@PathVariable Integer id) throws NotFoundException, BadRequestException {
        salaService.excluirSala(id);
    }

    @PutMapping("/{id}")
    @ResponseStatus(HttpStatus.OK)
    public void atualizarSala(@PathVariable Integer id, @RequestBody @Valid SalaDto salaDto) throws NotFoundException, BadRequestException {
        salaService.atualizarSala(id, salaDto);
    }


}
