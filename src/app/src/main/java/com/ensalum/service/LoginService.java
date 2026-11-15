package com.ensalum.service;

import com.ensalum.database.model.ProfessorEntity;
import com.ensalum.database.repository.IProfessorRepository;
import com.ensalum.dto.ProfessorDto;
import com.ensalum.exception.BadRequestException;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.stereotype.Service;
import java.util.List;

@Service
@RequiredArgsConstructor
public class LoginService{

    private final IProfessorRepository professorRepository;

    public List<ProfessorEntity> findAll() {return professorRepository.findAll();}



}
