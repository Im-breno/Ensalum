package com.ensalum.controller;

import com.ensalum.database.model.ReservaEntity;
import com.ensalum.dto.ReservaDto;
import com.ensalum.exception.BadRequestException;
import com.ensalum.exception.NotFoundException;
import com.ensalum.service.ReservaService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequiredArgsConstructor
@Validated
@RequestMapping("/reservas")
public class ReservaController {
    private final ReservaService reservaService;

    @GetMapping//ta dando erro
    @ResponseStatus(HttpStatus.OK)
    public List<ReservaDto> listarReservas() throws NotFoundException {
        return reservaService.listarReservas();
    }

    @GetMapping("/professor/{id}")
    @ResponseStatus(HttpStatus.OK)
    public List<ReservaDto> listarReservasProfessor(@PathVariable Integer id) throws NotFoundException {
        return reservaService.listarReservasProfessor(id);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public void criarReserva(@Valid @RequestBody ReservaDto reservaDto) throws BadRequestException {
        reservaService.criarReserva(reservaDto);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deletarReserva(@PathVariable Integer id) throws NotFoundException {
        reservaService.deletarReserva(id);
    }
}
