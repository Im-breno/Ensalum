package com.ensalum.database.repository;

import com.ensalum.database.model.ReservaSemanalEntity;
import com.ensalum.database.model.ProfessorEntity;
import com.ensalum.database.model.DiaDaSemanaEnum;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import java.time.LocalTime;
import java.util.List;

@Repository
public interface IReservaSemanalRepository extends JpaRepository<ReservaSemanalEntity, Integer> {
    void deleteByProfessor(ProfessorEntity professor);
    List<ReservaSemanalEntity> findByProfessor(ProfessorEntity professor);

    @Query("select (count(r) > 0) from ReservaSemanalEntity r where r.dia = :dia " +
            "and r.sala.id = :salaId and r.horarioInicial < :fim and r.horarioFinal > :inicio")
    boolean existeConflitoNaSala(@Param("dia") DiaDaSemanaEnum dia, @Param("salaId") Integer salaId,
                                 @Param("inicio") LocalTime inicio, @Param("fim") LocalTime fim);

    @Query("select (count(r) > 0) from ReservaSemanalEntity r where r.dia = :dia " +
            "and r.professor.id = :professorId and r.horarioInicial < :fim and r.horarioFinal > :inicio")
    boolean existeConflitoDoProfessor(@Param("dia") DiaDaSemanaEnum dia, @Param("professorId") Integer professorId,
                                      @Param("inicio") LocalTime inicio, @Param("fim") LocalTime fim);

    @Query("select (count(r) > 0) from ReservaSemanalEntity r where r.dia = :dia " +
            "and r.sala.id = :salaId and r.horarioInicial < :fim and r.horarioFinal > :inicio")
    boolean existeConflitoNaSalaNoDia(@Param("dia") DiaDaSemanaEnum dia, @Param("salaId") Integer salaId,
                                      @Param("inicio") LocalTime inicio, @Param("fim") LocalTime fim);
}
