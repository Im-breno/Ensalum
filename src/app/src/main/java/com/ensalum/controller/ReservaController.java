package com.ensalum.controller;

import com.ensalum.dto.ReservaDto;
import com.ensalum.dto.ReservaSemanalDto;
import com.ensalum.exception.BadRequestException;
import com.ensalum.exception.NotFoundException;
import com.ensalum.service.ReservaSemanalService;
import com.ensalum.service.ReservaService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequiredArgsConstructor
@Validated
@RequestMapping("/reservas")
public class ReservaController {
    private final ReservaService reservaService;
    private final ReservaSemanalService reservaSemanalService;

    @GetMapping
    @ResponseStatus(HttpStatus.OK)
    public List<ReservaDto> listarReservas() {
        return reservaService.listarReservas();
    }

    @GetMapping("/minhas")
    @ResponseStatus(HttpStatus.OK)
    public List<ReservaDto> listarMinhasReservas(Authentication autenticacao) throws NotFoundException {
        return reservaService.listarReservasProfessor(autenticacao.getName());
    }

    @GetMapping("/minhas/hoje")
    @ResponseStatus(HttpStatus.OK)
    public List<ReservaDto> listarMinhasReservasDeHoje(Authentication autenticacao) throws NotFoundException {
        return reservaService.listarReservasProfessorHoje(autenticacao.getName());
    }

    @GetMapping("/minhas/semanais")
    @ResponseStatus(HttpStatus.OK)
    public List<ReservaSemanalDto> listarMinhasReservasSemanais(Authentication autenticacao) throws NotFoundException {
        return reservaSemanalService.listarDoProfessor(autenticacao.getName());
    }

    @GetMapping("/semanais")
    @ResponseStatus(HttpStatus.OK)
    public List<ReservaSemanalDto> listarReservasSemanais() {
        return reservaSemanalService.listarTodas();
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
