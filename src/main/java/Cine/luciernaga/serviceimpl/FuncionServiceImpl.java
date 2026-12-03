/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */


package Cine.luciernaga.serviceimpl;

import Cine.luciernaga.domain.Funcion;
import Cine.luciernaga.repository.FuncionRepository;
import Cine.luciernaga.repository.ReservaRepository;
import Cine.luciernaga.service.FuncionService;
import java.time.LocalDateTime;
import java.math.BigDecimal;
import java.util.List;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class FuncionServiceImpl implements FuncionService {

    @Autowired
    private FuncionRepository funcionRepository;

    @Autowired
    private ReservaRepository reservaRepository;

    @Override
    @Transactional(readOnly = true)
    public List<Funcion> getFunciones(boolean activas) {

        if (activas) {
            return funcionRepository.findByActivaTrue();
        }

        return funcionRepository.findAll();
    }

    @Override
    @Transactional(readOnly = true)
    public Funcion getFuncion(Long id) {
        return funcionRepository.findById(id).orElse(null);
    }

    @Override
    @Transactional
    public void save(Funcion funcion) {

        if (funcion.getCapacidad() == null
                || funcion.getCapacidad() <= 0
                || funcion.getCapacidad() > 65535) {
            throw new IllegalArgumentException(
                    "La capacidad debe estar entre 1 y 65535.");
        }

        if (funcion.getPrecio() == null
                || funcion.getPrecio().compareTo(BigDecimal.ZERO) < 0) {
            throw new IllegalArgumentException(
                    "El precio no puede ser negativo.");
        }

        if (funcion.getFechaHora() == null) {
            throw new IllegalArgumentException(
                    "Debe indicar la fecha y hora.");
        }

        if (funcion.getPelicula() == null
                || funcion.getPelicula().getId() == null) {
            throw new IllegalArgumentException(
                    "Debe seleccionar una película.");
        }

        if (funcion.getSala() == null
                || funcion.getSala().isBlank()) {
            throw new IllegalArgumentException(
                    "Debe indicar la sala.");
        }

        boolean duplicada;

        if (funcion.getId() == null) {

            duplicada = funcionRepository
                    .existsBySalaAndFechaHora(
                            funcion.getSala(),
                            funcion.getFechaHora());

        } else {

            funcionRepository.buscarParaReserva(funcion.getId())
                    .orElseThrow(() -> new IllegalArgumentException(
                            "Función no encontrada."));

            duplicada = funcionRepository
                    .existsBySalaAndFechaHoraAndIdNot(
                            funcion.getSala(),
                            funcion.getFechaHora(),
                            funcion.getId());

            Long reservadas = reservaRepository
                    .sumarEntradasConfirmadas(funcion.getId());

            if (funcion.getCapacidad() < reservadas) {
                throw new IllegalArgumentException(
                        "La capacidad no puede ser menor "
                        + "a las entradas confirmadas.");
            }
        }

        if (duplicada) {
            throw new IllegalArgumentException(
                    "Ya existe una función en esa sala "
                    + "con la misma fecha y hora.");
        }

        funcionRepository.save(funcion);
    }

    @Override
    @Transactional
    public void cambiarEstado(Long id) {

        Funcion funcion = funcionRepository.buscarParaReserva(id)
                .orElseThrow(() -> new IllegalArgumentException(
                        "Función no encontrada."));

        funcion.setActiva(!funcion.isActiva());

        funcionRepository.save(funcion);
    }

    @Override
    @Transactional(readOnly = true)
    public List<Funcion> getProximasFunciones() {

        return funcionRepository
                .findByActivaTrueAndPelicula_ActivaTrueAndFechaHoraAfterOrderByFechaHoraAsc(
                        LocalDateTime.now());
    }

    @Override
    @Transactional(readOnly = true)
    public List<Funcion> getFuncionesPorPelicula(Long peliculaId) {

        return funcionRepository.findByPelicula_Id(peliculaId);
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

