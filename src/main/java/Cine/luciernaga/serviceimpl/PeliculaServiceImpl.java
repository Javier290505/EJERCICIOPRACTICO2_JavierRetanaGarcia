/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */


package Cine.luciernaga.serviceimpl;

import Cine.luciernaga.domain.Pelicula;
import Cine.luciernaga.repository.PeliculaRepository;
import Cine.luciernaga.service.PeliculaService;
import java.util.List;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class PeliculaServiceImpl implements PeliculaService {

    @Autowired
    private PeliculaRepository peliculaRepository;

    @Override
    @Transactional(readOnly = true)
    public List<Pelicula> getPeliculas(boolean activas) {

        if (activas) {
            return peliculaRepository.findByActivaTrue();
        }

        return peliculaRepository.findAll();
    }

    @Override
    @Transactional(readOnly = true)
    public Pelicula getPelicula(Long id) {
        return peliculaRepository.findById(id).orElse(null);
    }

    @Override
    @Transactional
    public void save(Pelicula pelicula) {

        if (pelicula.getDuracionMin() == null
                || pelicula.getDuracionMin() <= 0
                || pelicula.getDuracionMin() > 65535) {
            throw new IllegalArgumentException(
                    "La duración debe estar entre 1 y 65535 minutos.");
        }

        peliculaRepository.save(pelicula);
    }

    @Override
    @Transactional
    public void cambiarEstado(Long id) {

        Pelicula pelicula = peliculaRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException(
                        "Película no encontrada."));

        pelicula.setActiva(!pelicula.isActiva());

        peliculaRepository.save(pelicula);
    }

    @Override
    @Transactional(readOnly = true)
    public List<Pelicula> buscarPorTitulo(String titulo) {
        return peliculaRepository
                .findByTituloContainingIgnoreCase(titulo);
    }

    @Override
    @Transactional(readOnly = true)
    public List<Pelicula> buscarPorGenero(String genero) {
        return peliculaRepository
                .findByGeneroIgnoreCase(genero);
    }
}

