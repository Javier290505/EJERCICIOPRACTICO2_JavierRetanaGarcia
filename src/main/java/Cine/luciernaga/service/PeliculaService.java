/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Interface.java to edit this template
 */


package Cine.luciernaga.service;

import Cine.luciernaga.domain.Pelicula;
import java.util.List;

public interface PeliculaService {

    public List<Pelicula> getPeliculas(boolean activas);

    public Pelicula getPelicula(Long id);

    public void save(Pelicula pelicula);

    public void cambiarEstado(Long id);

    public List<Pelicula> buscarPorTitulo(String titulo);

    public List<Pelicula> buscarPorGenero(String genero);
}

