package com.proyecto.gestorcine.controller.web;

import com.proyecto.gestorcine.entity.Administrador;
import com.proyecto.gestorcine.service.UsuarioService;
import jakarta.servlet.http.HttpSession;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestParam;

@Controller
public class AdministracionWebController {

    private final UsuarioService usuarioService;

    public AdministracionWebController(UsuarioService usuarioService) {
        this.usuarioService = usuarioService;
    }

    // PANEL PRINCIPAL
    @GetMapping("/admin")
    public String administracion(HttpSession session, Model model) {
        if (SesionWeb.usuario(session) == null) {
            return "redirect:/";
        }
        if (!SesionWeb.esAdministrador(session)) {
            return "redirect:/cuenta";
        }
        model.addAttribute("rolUsuario", SesionWeb.rol(session));
        return "administracion";
    }

    // LISTAR ADMINISTRADORES
    @GetMapping("/admin/administradores")
    public String listarAdministradores(
            HttpSession session,
            Model model) {
        if (!SesionWeb.esAdminPadre(session)) {
            return "redirect:/cuenta";
        }
        model.addAttribute("usuarioActual", SesionWeb.usuario(session));
        model.addAttribute("administradores",
                usuarioService.listarAdministradores());
        return "admin_fragments/administradores :: administradores";
    }

    // REGISTRAR ADMINISTRADOR
    @PostMapping("/admin/administradores")
    public String registrarAdministrador(
            @RequestParam("nuevoUsuario") String usuario,
            @RequestParam("nuevaContrasena") String contrasena,
            @RequestParam("confirmarContrasena") String confirmarContrasena,
            HttpSession session,
            Model model) {
        if (!SesionWeb.esAdminPadre(session)) {
            return "redirect:/cuenta";
        }
        try {
            if (!contrasena.equals(confirmarContrasena)) {
                throw new IllegalArgumentException(
                        "Las contraseñas no coinciden."
                );
            }
            int contrasenaNumerica = Integer.parseInt(contrasena);
            Administrador administrador = new Administrador();
            administrador.setUsuario(usuario);
            administrador.setContrasena(contrasenaNumerica);
            usuarioService.registrarAdministrador(administrador);
            model.addAttribute(
                    "mensaje",
                    "Administrador registrado correctamente."
            );
        } catch (NumberFormatException e) {
            model.addAttribute(
                    "error",
                    "La contraseña debe contener un número válido."
            );
        } catch (IllegalArgumentException e) {
            model.addAttribute("error", e.getMessage());
        }
        model.addAttribute("usuarioActual", SesionWeb.usuario(session));
        model.addAttribute("administradores",
                usuarioService.listarAdministradores());
        return "admin_fragments/administradores :: administradores";
    }

    // ELIMINAR ADMINISTRADOR
    @PostMapping("/admin/administradores/{usuario}/eliminar")
    public String eliminarAdministrador(
            @PathVariable String usuario,
            HttpSession session,
            Model model) {
        if (!SesionWeb.esAdminPadre(session)) {
            return "redirect:/cuenta";
        }
        try {
            usuarioService.eliminarAdministrador(usuario);
            model.addAttribute(
                    "mensaje",
                    "Administrador eliminado correctamente."
            );
        } catch (IllegalArgumentException e) {
            model.addAttribute("error", e.getMessage());
        }
        model.addAttribute("usuarioActual", SesionWeb.usuario(session));
        model.addAttribute("administradores",
                usuarioService.listarAdministradores());
        return "admin_fragments/administradores :: administradores";
    }

    @GetMapping("/admin/inicio")
    public String inicio(HttpSession session) {
        if (!SesionWeb.esAdministrador(session)) {
            return "redirect:/cuenta";
        }

        return "admin_fragments/inicio :: inicio";
    }
}