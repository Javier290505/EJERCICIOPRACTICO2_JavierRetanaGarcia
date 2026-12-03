/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Interface.java to edit this template
 */


package Cine.luciernaga.service;

import Cine.luciernaga.domain.Funcion;
import java.util.List;

public interface FuncionService {

    public List<Funcion> getFunciones(boolean activas);

    public Funcion getFuncion(Long id);

    public void save(Funcion funcion);

    public void cambiarEstado(Long id);

    public List<Funcion> getProximasFunciones();

    public List<Funcion> getFuncionesPorPelicula(Long peliculaId);

    public int getDisponibilidad(Long funcionId);
}

