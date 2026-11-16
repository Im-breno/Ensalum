package com.ensalum.database.repository;

import com.ensalum.database.model.ProfessorEntity;
import com.ensalum.database.model.ReservaEntity;
import com.ensalum.database.model.SalaEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;
import java.util.Optional;

@Repository
public interface IReservaRepository extends JpaRepository<ReservaEntity, Integer> {

    Optional<ReservaEntity> findById(Integer id);

    List<ReservaEntity> findByProfessor(ProfessorEntity professor);

    List<ReservaEntity> findAll();

    List<ReservaEntity> findAllByDataAndHorarioInicial(LocalDate data, LocalTime horarioInicial);

    Optional<ReservaEntity> findByDataAndHorarioInicialAndSalaId(LocalDate data, LocalTime horarioInicial, Integer salaId);
}
