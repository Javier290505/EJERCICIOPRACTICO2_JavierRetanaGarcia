/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */


package Cine.luciernaga.controllers;

import Cine.luciernaga.domain.Usuario;
import Cine.luciernaga.service.UsuarioService;
import java.nio.charset.StandardCharsets;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/registro")
public class RegistroController {

    @Autowired
    private UsuarioService usuarioService;

    @GetMapping
    public String registro(Model model) {

        model.addAttribute("usuario", new Usuario());

        return "registro";
    }

    @PostMapping
    public String registrar(
            @RequestParam String nombre,
            @RequestParam String email,
            @RequestParam String password,
            @RequestParam String confirmarPassword,
            RedirectAttributes redirectAttributes) {

        try {

            nombre = nombre.trim();
            email = email.trim();

            if (nombre.isBlank() || email.isBlank()
                    || password.isBlank()
                    || confirmarPassword.isBlank()) {

                throw new IllegalArgumentException(
                        "Debe completar todos los campos.");
            }

            if (nombre.length() > 150 || email.length() > 200) {

                throw new IllegalArgumentException(
                        "El nombre o correo supera la longitud permitida.");
            }

            if (!email.matches("^[^\\s@]+@[^\\s@]+\\.[^\\s@]+$")) {

                throw new IllegalArgumentException(
                        "Ingrese un correo electrónico válido.");
            }

            if (password.length() < 8) {

                throw new IllegalArgumentException(
                        "La contraseña debe tener al menos 8 caracteres.");
            }

            if (password.getBytes(StandardCharsets.UTF_8).length > 72) {

                throw new IllegalArgumentException(
                        "La contraseña supera la longitud permitida.");
            }

            if (!password.equals(confirmarPassword)) {

                throw new IllegalArgumentException(
                        "Las contraseñas no coinciden.");
            }

            if (usuarioService.existeEmail(email)) {

                throw new IllegalArgumentException(
                        "El correo electrónico ya está registrado.");
            }

            Usuario usuario = new Usuario();

            usuario.setNombre(nombre);
            usuario.setEmail(email);
            usuario.setPassword(password);

            usuarioService.registrar(usuario);

            redirectAttributes.addFlashAttribute(
                    "todoOk",
                    "Cuenta creada correctamente. Ya puede iniciar sesión.");

            return "redirect:/login";

        } catch (IllegalArgumentException e) {

            redirectAttributes.addFlashAttribute(
                    "error", e.getMessage());

        } catch (Exception e) {

            redirectAttributes.addFlashAttribute(
                    "error",
                    "No se pudo completar el registro.");
        }

        return "redirect:/registro";
    }
}

