/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */


package Cine.luciernaga.controllers;

import Cine.luciernaga.domain.Funcion;
import Cine.luciernaga.domain.Usuario;
import Cine.luciernaga.service.ReservaService;
import Cine.luciernaga.service.FuncionService;
import Cine.luciernaga.service.UsuarioService;
import java.security.Principal;
import java.time.LocalDateTime;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/reservas")
public class ReservaController {

    @Autowired
    private ReservaService reservaService;

    @Autowired
    private FuncionService funcionService;

    @Autowired
    private UsuarioService usuarioService;

    @GetMapping("/listado")
    public String listado(Principal principal, Model model) {

        Usuario usuario = usuarioService
                .getUsuarioPorEmail(principal.getName());

        if (usuario == null || !usuario.isActivo()) {
            return "redirect:/login?error";
        }

        var reservas = reservaService
                .getReservasPorUsuario(usuario.getId());

        model.addAttribute("reservas", reservas);
        model.addAttribute("totalReservas", reservas.size());
        model.addAttribute("ahora", LocalDateTime.now());

        return "reserva/listado";
    }

    @GetMapping("/nueva/{id}")
    public String nueva(
            @PathVariable Long id,
            Model model,
            RedirectAttributes redirectAttributes) {

        Funcion funcion = funcionService.getFuncion(id);

        if (funcion == null
                || !funcion.isActiva()
                || !funcion.getPelicula().isActiva()
                || !funcion.getFechaHora().isAfter(
                        LocalDateTime.now())) {

            redirectAttributes.addFlashAttribute(
                    "error",
                    "La función no está disponible.");

            return "redirect:/cartelera";
        }

        int disponibilidad =
                reservaService.getDisponibilidad(id);

        if (disponibilidad <= 0) {

            redirectAttributes.addFlashAttribute(
                    "error",
                    "No hay entradas disponibles.");

            return "redirect:/cartelera";
        }

        model.addAttribute("funcion", funcion);
        model.addAttribute("disponibilidad", disponibilidad);

        return "reserva/nueva";
    }

    @PostMapping("/guardar")
    public String guardar(
            @RequestParam Long funcionId,
            @RequestParam Integer cantidad,
            Principal principal,
            RedirectAttributes redirectAttributes) {

        try {

            Usuario usuario = usuarioService
                    .getUsuarioPorEmail(principal.getName());

            if (usuario == null || !usuario.isActivo()) {

                throw new IllegalArgumentException(
                        "Usuario no disponible.");
            }

            reservaService.reservar(
                    usuario.getId(),
                    funcionId,
                    cantidad);

            redirectAttributes.addFlashAttribute(
                    "todoOk",
                    "Reserva realizada correctamente.");

            return "redirect:/reservas/listado";

        } catch (IllegalArgumentException e) {

            redirectAttributes.addFlashAttribute(
                    "error", e.getMessage());

        } catch (Exception e) {

            redirectAttributes.addFlashAttribute(
                    "error",
                    "No se pudo realizar la reserva.");
        }

        return "redirect:/reservas/nueva/" + funcionId;
    }

    @PostMapping("/cancelar/{id}")
    public String cancelar(
            @PathVariable Long id,
            Principal principal,
            RedirectAttributes redirectAttributes) {

        try {

            Usuario usuario = usuarioService
                    .getUsuarioPorEmail(principal.getName());

            if (usuario == null || !usuario.isActivo()) {

                throw new IllegalArgumentException(
                        "Usuario no disponible.");
            }

            reservaService.cancelar(id, usuario.getId());

            redirectAttributes.addFlashAttribute(
                    "todoOk",
                    "Reserva cancelada correctamente.");

        } catch (IllegalArgumentException e) {

            redirectAttributes.addFlashAttribute(
                    "error", e.getMessage());

        } catch (Exception e) {

            redirectAttributes.addFlashAttribute(
                    "error",
                    "No se pudo cancelar la reserva.");
        }

        return "redirect:/reservas/listado";
    }
}

