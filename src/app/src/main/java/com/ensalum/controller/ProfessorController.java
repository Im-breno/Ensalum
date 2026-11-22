package com.ensalum.controller;

import com.ensalum.dto.ProfessorDto;
import com.ensalum.dto.ProfessorRespostaDto;
import com.ensalum.exception.BadRequestException;
import com.ensalum.exception.NotFoundException;
import com.ensalum.service.ProfessorService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/professor")
@RequiredArgsConstructor
public class ProfessorController {
    private final ProfessorService professorService;

    @PostMapping("/criar")
    @ResponseStatus(HttpStatus.CREATED)
    public ProfessorRespostaDto criarProfessor(@RequestBody @Valid ProfessorDto professorDto)
            throws BadRequestException, NotFoundException {
        return professorService.criarProfessor(professorDto);
    }

    @PatchMapping("/{id}/status")
    @ResponseStatus(HttpStatus.OK)
    public ProfessorRespostaDto alternarStatusProfessor(@PathVariable Integer id) throws NotFoundException {
        return professorService.alternarStatusProfessor(id);
    }

    @GetMapping
    @ResponseStatus(HttpStatus.OK)
    public List<ProfessorRespostaDto> listarProfessores() {
        return professorService.listarProfessores();
    }
}
