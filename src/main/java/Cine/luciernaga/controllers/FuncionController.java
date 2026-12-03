/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */


package Cine.luciernaga.controllers;

import Cine.luciernaga.domain.Funcion;
import Cine.luciernaga.service.FuncionService;
import Cine.luciernaga.service.PeliculaService;
import java.util.HashMap;
import java.util.Map;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/admin/funciones")
public class FuncionController {

    @Autowired
    private FuncionService funcionService;

    @Autowired
    private PeliculaService peliculaService;

    @GetMapping
    public String listado(Model model) {

        var funciones = funcionService.getFunciones(false);

        Map<Long, Integer> disponibilidades = new HashMap<>();

        for (Funcion funcion : funciones) {

            disponibilidades.put(
                    funcion.getId(),
                    funcionService.getDisponibilidad(funcion.getId()));
        }

        model.addAttribute("funciones", funciones);
        model.addAttribute("totalFunciones", funciones.size());
        model.addAttribute("funcion", new Funcion());
        model.addAttribute("peliculas",
                peliculaService.getPeliculas(false));
        model.addAttribute("disponibilidades", disponibilidades);

        return "funcion/listado";
    }

    @PostMapping("/guardar")
    public String guardar(
            @ModelAttribute Funcion funcion,
            RedirectAttributes redirectAttributes) {

        try {

            if (funcion.getPelicula() == null
                    || funcion.getPelicula().getId() == null) {

                throw new IllegalArgumentException(
                        "Debe seleccionar una película.");
            }

            var pelicula = peliculaService.getPelicula(
                    funcion.getPelicula().getId());

            if (pelicula == null) {

                throw new IllegalArgumentException(
                        "La película seleccionada no existe.");
            }

            funcion.setPelicula(pelicula);

            funcionService.save(funcion);

            redirectAttributes.addFlashAttribute(
                    "todoOk",
                    "Función guardada correctamente.");

        } catch (IllegalArgumentException e) {

            redirectAttributes.addFlashAttribute(
                    "error", e.getMessage());

        } catch (Exception e) {

            redirectAttributes.addFlashAttribute(
                    "error",
                    "No se pudo guardar la función. "
                    + "Verifique los datos ingresados.");
        }

        return "redirect:/admin/funciones";
    }

    @GetMapping("/modificar/{id}")
    public String modificar(
            @PathVariable Long id,
            Model model,
            RedirectAttributes redirectAttributes) {

        Funcion funcion = funcionService.getFuncion(id);

        if (funcion == null) {

            redirectAttributes.addFlashAttribute(
                    "error", "Función no encontrada.");

            return "redirect:/admin/funciones";
        }

        model.addAttribute("funcion", funcion);
        model.addAttribute("peliculas",
                peliculaService.getPeliculas(false));

        return "funcion/modifica";
    }

    @GetMapping("/detalle/{id}")
    public String detalle(
            @PathVariable Long id,
            Model model,
            RedirectAttributes redirectAttributes) {

        Funcion funcion = funcionService.getFuncion(id);

        if (funcion == null) {

            redirectAttributes.addFlashAttribute(
                    "error", "Función no encontrada.");

            return "redirect:/admin/funciones";
        }

        int disponibilidad =
                funcionService.getDisponibilidad(id);

        model.addAttribute("funcion", funcion);
        model.addAttribute("disponibilidad", disponibilidad);
        model.addAttribute("reservadas",
                funcion.getCapacidad() - disponibilidad);

        return "funcion/detalle";
    }

    @PostMapping("/estado/{id}")
    public String cambiarEstado(
            @PathVariable Long id,
            RedirectAttributes redirectAttributes) {

        try {

            funcionService.cambiarEstado(id);

            redirectAttributes.addFlashAttribute(
                    "todoOk",
                    "Estado actualizado correctamente.");

        } catch (Exception e) {

            redirectAttributes.addFlashAttribute(
                    "error",
                    "No se pudo actualizar el estado.");
        }

        return "redirect:/admin/funciones";
    }
}

