/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */


package Cine.luciernaga.controllers;

import Cine.luciernaga.domain.Funcion;
import Cine.luciernaga.service.FuncionService;
import java.time.LocalDate;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

@Controller
@RequestMapping("/cartelera")
public class CarteleraController {

    @Autowired
    private FuncionService funcionService;

    @GetMapping
    public String cartelera(
            @RequestParam(required = false) String titulo,
            @RequestParam(required = false) String genero,
            @RequestParam(required = false)
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
            LocalDate fecha,
            Model model) {

        List<Funcion> funciones =
                funcionService.getProximasFunciones();

        List<String> generos = funciones.stream()
                .map(f -> f.getPelicula().getGenero())
                .distinct()
                .sorted()
                .toList();

        if (titulo != null && !titulo.isBlank()) {

            funciones = funciones.stream()
                    .filter(f -> f.getPelicula().getTitulo()
                    .toLowerCase(Locale.ROOT)
                    .contains(titulo.trim().toLowerCase(Locale.ROOT)))
                    .toList();
        }

        if (genero != null && !genero.isBlank()) {

            funciones = funciones.stream()
                    .filter(f -> f.getPelicula().getGenero()
                    .equalsIgnoreCase(genero.trim()))
                    .toList();
        }

        if (fecha != null) {

            funciones = funciones.stream()
                    .filter(f -> f.getFechaHora().toLocalDate()
                    .equals(fecha))
                    .toList();
        }

        Map<Long, Integer> disponibilidades = new HashMap<>();

        for (Funcion funcion : funciones) {

            disponibilidades.put(
                    funcion.getId(),
                    funcionService.getDisponibilidad(funcion.getId()));
        }

        model.addAttribute("funciones", funciones);
        model.addAttribute("generos", generos);
        model.addAttribute("disponibilidades", disponibilidades);
        model.addAttribute("titulo", titulo);
        model.addAttribute("genero", genero);
        model.addAttribute("fecha", fecha);
        model.addAttribute("totalFunciones", funciones.size());

        return "cartelera";
    }
}

