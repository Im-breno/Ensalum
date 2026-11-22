package com.ensalum.database.repository;

import com.ensalum.database.model.ReservaEntity;
import com.ensalum.database.model.ReservaSemanalEntity;
import com.ensalum.database.model.ProfessorEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;

@Repository
public interface IReservaSemanalRepository extends JpaRepository<ReservaSemanalEntity, Integer> {
    void deleteByProfessor(ProfessorEntity professor);

    List<ReservaSemanalEntity> findAll();

    List<ReservaSemanalEntity> findByProfessor(ProfessorEntity professor);

    List<ReservaSemanalEntity> findBySala_Id(Integer salaId);

    boolean existsBySala_Id(Integer salaId);

    List<ReservaSemanalEntity> findAllByOrderByDiaAscHorarioInicialAsc();
}
