/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Interface.java to edit this template
 */


package Cine.luciernaga.repository;

import Cine.luciernaga.domain.Funcion;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface FuncionRepository extends JpaRepository<Funcion, Long> {

    List<Funcion> findByActivaTrue();

    List<Funcion> findByActivaTrueAndPelicula_ActivaTrueAndFechaHoraAfterOrderByFechaHoraAsc(
            LocalDateTime fechaHora);

    List<Funcion> findByPelicula_Id(Long peliculaId);

    boolean existsBySalaAndFechaHora(
            String sala, LocalDateTime fechaHora);

    boolean existsBySalaAndFechaHoraAndIdNot(
            String sala, LocalDateTime fechaHora, Long id);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("SELECT f FROM Funcion f WHERE f.id = :id")
    Optional<Funcion> buscarParaReserva(@Param("id") Long id);
}

