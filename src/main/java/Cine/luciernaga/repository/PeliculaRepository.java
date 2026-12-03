/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Interface.java to edit this template
 */


package Cine.luciernaga.repository;

import Cine.luciernaga.domain.Pelicula;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface PeliculaRepository extends JpaRepository<Pelicula, Long> {

    List<Pelicula> findByActivaTrue();

    List<Pelicula> findByTituloContainingIgnoreCase(String titulo);

    List<Pelicula> findByGeneroIgnoreCase(String genero);

    List<Pelicula> findByActivaTrueAndGeneroIgnoreCase(String genero);
}

