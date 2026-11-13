package com.ensalum.database.repository;


import com.ensalum.database.model.RecursoSalaEntity;
import com.ensalum.database.model.SalaEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;
import java.util.Set;

public interface ISalaRepository extends JpaRepository<SalaEntity, Integer> {

    Optional<SalaEntity> findByNome(String nome);

    // se pa fazer um find all pageble
    // List<SalaEntity> findAll();

    void deleteById(Integer id);

    // se pa fazer pageble
    List<SalaEntity> findByRecursos(Set<RecursoSalaEntity> recursos);

}
