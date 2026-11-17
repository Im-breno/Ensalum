package com.ensalum.database.repository;

import com.ensalum.database.model.RecursoSalaEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface IRecursoSalaRepository extends JpaRepository<RecursoSalaEntity, Integer> {

    Optional<RecursoSalaEntity> findById(Integer id);

    Optional<RecursoSalaEntity> findByNome(String nome);

    Optional<RecursoSalaEntity> findByNomeIgnoreCase(String nome);

    List<RecursoSalaEntity> findAll();
}
