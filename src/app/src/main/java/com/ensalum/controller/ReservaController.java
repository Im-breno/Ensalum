package com.ensalum.controller;

import com.ensalum.dto.ReservaDto;
import com.ensalum.exception.BadRequestException;
import com.ensalum.exception.NotFoundException;
import com.ensalum.service.ReservaService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.time.LocalDate;

@RestController
@RequiredArgsConstructor
@Validated
@RequestMapping("/reservas")
public class ReservaController {
    private final ReservaService reservaService;

    @GetMapping
    @ResponseStatus(HttpStatus.OK)
    public List<ReservaDto> listarReservas() {
        return reservaService.listarReservas();
    }

    @GetMapping("/minhas")
    @ResponseStatus(HttpStatus.OK)
    public List<ReservaDto> listarMinhasReservas(Authentication autenticacao,
            @RequestParam(required = false) LocalDate inicio,
            @RequestParam(required = false) LocalDate fim) throws NotFoundException {
        if (inicio != null || fim != null) {
            return reservaService.listarReservasProfessor(autenticacao.getName(), inicio, fim);
        }
        return reservaService.listarReservasProfessor(autenticacao.getName());
    }

    @GetMapping("/minhas/hoje")
    @ResponseStatus(HttpStatus.OK)
    public List<ReservaDto> listarMinhasReservasDeHoje(Authentication autenticacao) throws NotFoundException {
        return reservaService.listarReservasProfessorHoje(autenticacao.getName());
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public ReservaDto criarReserva(@Valid @RequestBody ReservaDto reservaDto,
                                   Authentication autenticacao) throws BadRequestException, NotFoundException {
        return reservaService.criarReserva(reservaDto, autenticacao.getName());
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deletarReserva(@PathVariable Integer id,
                               Authentication autenticacao) throws NotFoundException {
        reservaService.deletarReserva(id, autenticacao.getName());
    }
}
