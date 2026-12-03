/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */


package Cine.luciernaga.controllers;

import Cine.luciernaga.domain.Usuario;
import Cine.luciernaga.domain.Rol;
import Cine.luciernaga.service.UsuarioService;
import Cine.luciernaga.service.RolService;
import java.security.Principal;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/admin/usuarios")
public class UsuarioController {

    @Autowired
    private UsuarioService usuarioService;

    @Autowired
    private RolService rolService;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @GetMapping
    public String listado(Model model) {

        var usuarios = usuarioService.getUsuarios();

        model.addAttribute("usuarios", usuarios);
        model.addAttribute("totalUsuarios", usuarios.size());
        model.addAttribute("usuario", new Usuario());
        model.addAttribute("roles", rolService.getRoles());

        return "usuario/listado";
    }

    @PostMapping("/guardar")
    public String guardar(
            @ModelAttribute Usuario usuario,
            Principal principal,
            RedirectAttributes redirectAttributes) {

        try {

            if (usuario.getNombre() == null
                    || usuario.getNombre().isBlank()
                    || usuario.getEmail() == null
                    || usuario.getEmail().isBlank()) {

                throw new IllegalArgumentException(
                        "Debe completar los campos obligatorios.");
            }

            usuario.setNombre(usuario.getNombre().trim());
            usuario.setEmail(usuario.getEmail().trim());

            if (usuario.getRol() == null
                    || usuario.getRol().getId() == null) {

                throw new IllegalArgumentException(
                        "Debe seleccionar un rol.");
            }

            Rol rol = rolService.getRol(usuario.getRol().getId());

            if (rol == null) {
                throw new IllegalArgumentException(
                        "El rol seleccionado no existe.");
            }

            usuario.setRol(rol);

            Usuario existente = usuarioService
                    .getUsuarioPorEmail(usuario.getEmail());

            if (existente != null
                    && !existente.getId().equals(usuario.getId())) {

                throw new IllegalArgumentException(
                        "El correo electrónico ya está registrado.");
            }

            if (usuario.getId() == null) {

                if (usuario.getPassword() == null
                        || usuario.getPassword().isBlank()) {

                    throw new IllegalArgumentException(
                            "Debe ingresar una contraseña.");
                }

                usuario.setPassword(
                        passwordEncoder.encode(usuario.getPassword()));

            } else {

                Usuario anterior =
                        usuarioService.getUsuario(usuario.getId());

                if (anterior == null) {

                    throw new IllegalArgumentException(
                            "Usuario no encontrado.");
                }

                if (anterior.getEmail().equalsIgnoreCase(
                        principal.getName())
                        && (!usuario.isActivo()
                        || !"ADMIN".equals(rol.getNombre())
                        || !anterior.getEmail().equals(usuario.getEmail()))) {

                    throw new IllegalArgumentException(
                            "No puede desactivar su propia cuenta, "
                            + "cambiar su rol ni modificar su correo.");
                }

                if (usuario.getPassword() == null
                        || usuario.getPassword().isBlank()) {

                    usuario.setPassword(anterior.getPassword());

                } else {

                    usuario.setPassword(
                            passwordEncoder.encode(usuario.getPassword()));
                }
            }

            usuarioService.save(usuario);

            redirectAttributes.addFlashAttribute(
                    "todoOk",
                    "Usuario guardado correctamente.");

        } catch (IllegalArgumentException e) {

            redirectAttributes.addFlashAttribute(
                    "error", e.getMessage());

        } catch (Exception e) {

            redirectAttributes.addFlashAttribute(
                    "error",
                    "No se pudo guardar el usuario.");
        }

        return "redirect:/admin/usuarios";
    }

    @GetMapping("/modificar/{id}")
    public String modificar(
            @PathVariable Long id,
            Model model,
            RedirectAttributes redirectAttributes) {

        Usuario usuario = usuarioService.getUsuario(id);

        if (usuario == null) {

            redirectAttributes.addFlashAttribute(
                    "error", "Usuario no encontrado.");

            return "redirect:/admin/usuarios";
        }

        model.addAttribute("usuario", usuario);
        model.addAttribute("roles", rolService.getRoles());

        return "usuario/modifica";
    }

    @GetMapping("/detalle/{id}")
    public String detalle(
            @PathVariable Long id,
            Model model,
            RedirectAttributes redirectAttributes) {

        Usuario usuario = usuarioService.getUsuario(id);

        if (usuario == null) {

            redirectAttributes.addFlashAttribute(
                    "error", "Usuario no encontrado.");

            return "redirect:/admin/usuarios";
        }

        model.addAttribute("usuario", usuario);

        return "usuario/detalle";
    }

    @PostMapping("/estado/{id}")
    public String cambiarEstado(
            @PathVariable Long id,
            Principal principal,
            RedirectAttributes redirectAttributes) {

        try {

            Usuario usuario = usuarioService.getUsuario(id);

            if (usuario == null) {

                throw new IllegalArgumentException(
                        "Usuario no encontrado.");
            }

            if (usuario.getEmail().equalsIgnoreCase(
                    principal.getName())) {

                throw new IllegalArgumentException(
                        "No puede desactivar su propia cuenta.");
            }

            usuarioService.cambiarEstado(id);

            redirectAttributes.addFlashAttribute(
                    "todoOk",
                    "Estado actualizado correctamente.");

        } catch (IllegalArgumentException e) {

            redirectAttributes.addFlashAttribute(
                    "error", e.getMessage());

        } catch (Exception e) {

            redirectAttributes.addFlashAttribute(
                    "error",
                    "No se pudo actualizar el estado.");
        }

        return "redirect:/admin/usuarios";
    }
}

