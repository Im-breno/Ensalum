package com.ensalum.database.repository;

import com.ensalum.database.model.ProfessorEntity;
import com.ensalum.database.model.ReservaEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;
import java.util.Optional;

public interface IReservaRepository extends JpaRepository<ReservaEntity, Integer> {
    List<ReservaEntity> findByProfessor(ProfessorEntity professor);

    void deleteByProfessor(ProfessorEntity professor);

    List<ReservaEntity> findAllByOrderByDataDescHorarioInicialDesc();

    boolean existsBySala_Id(Integer salaId);

    List<ReservaEntity> findBySala_IdAndDataGreaterThanEqual(Integer salaId, LocalDate data);

    @Query("select (count(r) > 0) from ReservaEntity r " +
            "where r.sala.id = :salaId and r.data = :data " +
            "and r.horarioInicial < :horarioFinal and r.horarioFinal > :horarioInicial")
    boolean existeConflitoNaSala(@Param("salaId") Integer salaId,
                                 @Param("data") LocalDate data,
                                 @Param("horarioInicial") LocalTime horarioInicial,
                                 @Param("horarioFinal") LocalTime horarioFinal);
}
