/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Interface.java to edit this template
 */


package Cine.luciernaga.service;

import Cine.luciernaga.domain.Reserva;
import java.util.List;

public interface ReservaService {

    public List<Reserva> getReservas();

    public Reserva getReserva(Long id);

    public List<Reserva> getReservasPorUsuario(Long usuarioId);

    public List<Reserva> getReservasPorFuncion(Long funcionId);

    public void reservar(Long usuarioId, Long funcionId, Integer cantidad);

    public void cancelar(Long reservaId, Long usuarioId);

    public int getDisponibilidad(Long funcionId);
}
