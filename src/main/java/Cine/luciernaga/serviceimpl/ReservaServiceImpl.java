/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */


package Cine.luciernaga.serviceimpl;

import Cine.luciernaga.domain.Reserva;
import Cine.luciernaga.domain.Usuario;
import Cine.luciernaga.domain.Funcion;
import Cine.luciernaga.repository.ReservaRepository;
import Cine.luciernaga.repository.UsuarioRepository;
import Cine.luciernaga.repository.FuncionRepository;
import Cine.luciernaga.service.ReservaService;
import java.time.LocalDateTime;
import java.util.List;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class ReservaServiceImpl implements ReservaService {

    @Autowired
    private ReservaRepository reservaRepository;

    @Autowired
    private UsuarioRepository usuarioRepository;

    @Autowired
    private FuncionRepository funcionRepository;

    @Override
    @Transactional(readOnly = true)
    public List<Reserva> getReservas() {
        return reservaRepository.findAll();
    }

    @Override
    @Transactional(readOnly = true)
    public Reserva getReserva(Long id) {
        return reservaRepository.findById(id).orElse(null);
    }

    @Override
    @Transactional(readOnly = true)
    public List<Reserva> getReservasPorUsuario(Long usuarioId) {
        return reservaRepository
                .findByUsuario_IdOrderByFechaCreacionDesc(usuarioId);
    }

    @Override
    @Transactional(readOnly = true)
    public List<Reserva> getReservasPorFuncion(Long funcionId) {
        return reservaRepository.findByFuncion_Id(funcionId);
    }

    @Override
    @Transactional
    public void reservar(Long usuarioId, Long funcionId,
            Integer cantidad) {

        if (cantidad == null || cantidad <= 0) {
            throw new IllegalArgumentException(
                    "La cantidad debe ser mayor que cero.");
        }

        Funcion funcion = funcionRepository
                .buscarParaReserva(funcionId)
                .orElseThrow(() -> new IllegalArgumentException(
                        "Función no encontrada."));

        Usuario usuario = usuarioRepository.findById(usuarioId)
                .orElseThrow(() -> new IllegalArgumentException(
                        "Usuario no encontrado."));

        if (!usuario.isActivo()) {
            throw new IllegalArgumentException(
                    "El usuario se encuentra inactivo.");
        }

        if (!funcion.isActiva()) {
            throw new IllegalArgumentException(
                    "La función se encuentra inactiva.");
        }

        if (!funcion.getPelicula().isActiva()) {
            throw new IllegalArgumentException(
                    "La película se encuentra inactiva.");
        }

        if (!funcion.getFechaHora().isAfter(LocalDateTime.now())) {
            throw new IllegalArgumentException(
                    "La función ya no está disponible.");
        }

        Long reservadas = reservaRepository
                .sumarEntradasConfirmadas(funcionId);

        long disponibles = funcion.getCapacidad() - reservadas;

        if (cantidad > disponibles) {
            throw new IllegalArgumentException(
                    "No hay suficientes entradas disponibles.");
        }

        Reserva reserva = new Reserva();

        reserva.setUsuario(usuario);
        reserva.setFuncion(funcion);
        reserva.setCantidad(cantidad);
        reserva.setEstado("CONFIRMADA");
        reserva.setFechaCreacion(LocalDateTime.now());

        reservaRepository.save(reserva);
    }

    @Override
    @Transactional
    public void cancelar(Long reservaId, Long usuarioId) {

        Reserva reserva = reservaRepository.findById(reservaId)
                .orElseThrow(() -> new IllegalArgumentException(
                        "Reserva no encontrada."));

        if (!reserva.getUsuario().getId().equals(usuarioId)) {
            throw new IllegalArgumentException(
                    "No puedes cancelar reservas de otro usuario.");
        }

        Funcion funcion = funcionRepository
                .buscarParaReserva(reserva.getFuncion().getId())
                .orElseThrow(() -> new IllegalArgumentException(
                        "Función no encontrada."));

        if ("CANCELADA".equals(reserva.getEstado())) {
            throw new IllegalArgumentException(
                    "La reserva ya se encuentra cancelada.");
        }

        if (!funcion.getFechaHora().isAfter(LocalDateTime.now())) {
            throw new IllegalArgumentException(
                    "No puedes cancelar una función que ya comenzó.");
        }

        reserva.setEstado("CANCELADA");

        reservaRepository.save(reserva);
    }

    @Override
    @Transactional(readOnly = true)
    public int getDisponibilidad(Long funcionId) {

        Funcion funcion = funcionRepository.findById(funcionId)
                .orElseThrow(() -> new IllegalArgumentException(
                        "Función no encontrada."));

        Long reservadas = reservaRepository
                .sumarEntradasConfirmadas(funcionId);

        return (int) Math.max(
                0, funcion.getCapacidad() - reservadas);
    }
}

