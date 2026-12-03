/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */


package Cine.luciernaga.controllers;

import Cine.luciernaga.domain.Pelicula;
import Cine.luciernaga.service.PeliculaService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/admin/peliculas")
public class PeliculaController {

    @Autowired
    private PeliculaService peliculaService;

    @GetMapping
    public String listado(Model model) {

        var peliculas = peliculaService.getPeliculas(false);

        model.addAttribute("peliculas", peliculas);
        model.addAttribute("totalPeliculas", peliculas.size());
        model.addAttribute("pelicula", new Pelicula());

        return "pelicula/listado";
    }

    @PostMapping("/guardar")
    public String guardar(
            @ModelAttribute Pelicula pelicula,
            RedirectAttributes redirectAttributes) {

        try {

            if (pelicula.getTitulo() == null
                    || pelicula.getTitulo().isBlank()
                    || pelicula.getGenero() == null
                    || pelicula.getGenero().isBlank()
                    || pelicula.getSinopsis() == null
                    || pelicula.getSinopsis().isBlank()) {

                throw new IllegalArgumentException(
                        "Debe completar todos los campos.");
            }

            if (pelicula.getId() != null
                    && peliculaService.getPelicula(
                            pelicula.getId()) == null) {

                throw new IllegalArgumentException(
                        "La película no existe.");
            }

            peliculaService.save(pelicula);

            redirectAttributes.addFlashAttribute(
                    "todoOk",
                    "Película guardada correctamente.");

        } catch (Exception e) {

            redirectAttributes.addFlashAttribute(
                    "error",
                    "No se pudo guardar la película. "
                    + "Verifique los datos ingresados.");
        }

        return "redirect:/admin/peliculas";
    }

    @GetMapping("/modificar/{id}")
    public String modificar(
            @PathVariable Long id,
            Model model,
            RedirectAttributes redirectAttributes) {

        Pelicula pelicula = peliculaService.getPelicula(id);

        if (pelicula == null) {

            redirectAttributes.addFlashAttribute(
                    "error", "Película no encontrada.");

            return "redirect:/admin/peliculas";
        }

        model.addAttribute("pelicula", pelicula);

        return "pelicula/modifica";
    }

    @GetMapping("/detalle/{id}")
    public String detalle(
            @PathVariable Long id,
            Model model,
            RedirectAttributes redirectAttributes) {

        Pelicula pelicula = peliculaService.getPelicula(id);

        if (pelicula == null) {

            redirectAttributes.addFlashAttribute(
                    "error", "Película no encontrada.");

            return "redirect:/admin/peliculas";
        }

        model.addAttribute("pelicula", pelicula);

        return "pelicula/detalle";
    }

    @PostMapping("/estado/{id}")
    public String cambiarEstado(
            @PathVariable Long id,
            RedirectAttributes redirectAttributes) {

        try {

            peliculaService.cambiarEstado(id);

            redirectAttributes.addFlashAttribute(
                    "todoOk",
                    "Estado actualizado correctamente.");

        } catch (Exception e) {

            redirectAttributes.addFlashAttribute(
                    "error",
                    "No se pudo actualizar el estado.");
        }

        return "redirect:/admin/peliculas";
    }
}

