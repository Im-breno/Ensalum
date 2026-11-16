package com.ensalum.controller;

import com.ensalum.database.model.ProfessorEntity;
import com.ensalum.dto.ProfessorDto;
import com.ensalum.exception.BadRequestException;
import com.ensalum.exception.NotFoundException;
import com.ensalum.service.ProfessorService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Repository;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/professor")
@RequiredArgsConstructor
@Validated
public class ProfessorController {
    private final ProfessorService professorService;

    @PostMapping("/criar")
    @ResponseStatus(HttpStatus.CREATED)
    public ProfessorDto criarProfessor (@RequestBody @Valid ProfessorDto professorDto) throws BadRequestException {
        professorService.criarProfessor(professorDto);
        return professorDto;
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void desativarProfessor(@PathVariable Integer id) throws NotFoundException, BadRequestException {
        professorService.desativarProfessor(id);
    }

    @GetMapping
    @ResponseStatus(HttpStatus.OK)
    public List<ProfessorEntity> listarProfessores(){
        return professorService.listarProfessores();
    }

}
