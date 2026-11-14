package com.ensalum.database.repository;

import com.ensalum.database.model.ProfessorEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface IProfessorRepository extends JpaRepository<ProfessorEntity, Long> {

    public Optional<ProfessorEntity> findByEmail(String email);

    public Optional<ProfessorEntity> findById(Integer id);

    public List<ProfessorEntity> findAll();
}
