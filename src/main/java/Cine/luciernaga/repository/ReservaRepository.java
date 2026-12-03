/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Interface.java to edit this template
 */


package Cine.luciernaga.repository;

import Cine.luciernaga.domain.Reserva;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface ReservaRepository extends JpaRepository<Reserva, Long> {

    List<Reserva> findByUsuario_IdOrderByFechaCreacionDesc(Long usuarioId);

    List<Reserva> findByFuncion_Id(Long funcionId);

    List<Reserva> findByEstado(String estado);

    boolean existsByFuncion_Id(Long funcionId);

    boolean existsByUsuario_Id(Long usuarioId);

    @Query("""
           SELECT COALESCE(SUM(r.cantidad), 0)
           FROM Reserva r
           WHERE r.funcion.id = :funcionId
           AND r.estado = 'CONFIRMADA'
           """)
    Long sumarEntradasConfirmadas(@Param("funcionId") Long funcionId);
}

