package com.proyecto.gestorcine.controller.web;

import com.proyecto.gestorcine.entity.Sala;
import com.proyecto.gestorcine.service.SalaService;
import jakarta.servlet.http.HttpSession;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

@Controller
public class SalasWebAdminController {
    private final SalaService salaService;

    public SalasWebAdminController(
            SalaService salaService) {
        this.salaService = salaService;
    }

    // MOSTRAR SALAS
    @GetMapping("/admin/salas")
    public String salas(Model model, HttpSession session) {
        if (!SesionWeb.esAdministrador(session)) {
            return "redirect:/";
        }
        model.addAttribute("salas", salaService.findAll());
        model.addAttribute("sala", new Sala());

        return "admin_fragments/salas :: salas-butacas";
    }

    // REGISTRAR SALA Y GENERAR SUS BUTACAS
    @PostMapping("/admin/salas")
    public String registrarSala(
            @ModelAttribute Sala sala,
            @RequestParam(defaultValue = "10") int asientosPorFila,
            Model model,
            HttpSession session) {

        if (!SesionWeb.esAdministrador(session)) {
            return "redirect:/";
        }

        salaService.crear(sala, asientosPorFila);

        model.addAttribute("salas", salaService.findAll());
        model.addAttribute("sala", new Sala());

        return "admin_fragments/salas :: salas-butacas";
    }

    // CARGAR SALA PARA EDITAR
    @GetMapping("/admin/salas/{id}/editar")
    public String editarSala(
            @PathVariable Integer id,
            Model model,
            HttpSession session) {

        if (!SesionWeb.esAdministrador(session)) {
            return "redirect:/";
        }

        model.addAttribute("sala", salaService.findById(id));

        return "admin_fragments/salas :: formularioSala";
    }

    // ACTUALIZAR SALA
    @PostMapping("/admin/salas/{id}/editar")
    public String actualizarSala(
            @PathVariable Integer id,
            @ModelAttribute Sala sala,
            Model model,
            HttpSession session) {

        if (!SesionWeb.esAdministrador(session)) {
            return "redirect:/";
        }

        Sala existente = salaService.findById(id);

        existente.setFormato(sala.getFormato());
        existente.setEstado(sala.isEstado());

        salaService.save(existente);

        model.addAttribute("salas", salaService.findAll());
        model.addAttribute("sala", new Sala());

        return "admin_fragments/salas :: salas-butacas";
    }

    // ELIMINAR SALA Y SUS BUTACAS
    @PostMapping("/admin/salas/{id}/eliminar")
    public String eliminarSala(
            @PathVariable Integer id,
            Model model,
            HttpSession session) {

        if (!SesionWeb.esAdministrador(session)) {
            return "redirect:/";
        }

        salaService.delete(id);

        model.addAttribute("salas", salaService.findAll());
        model.addAttribute("sala", new Sala());

        return "admin_fragments/salas :: salas-butacas";
    }

    // =========================================
    // BUTACAS
    // =========================================

    // CONSULTAR BUTACAS DE UNA SALA
    @GetMapping("/admin/salas/butacas")
    public String consultarButacas(
            @RequestParam Integer salaId,
            Model model,
            HttpSession session) {

        if (!SesionWeb.esAdministrador(session)) {
            return "redirect:/";
        }

        model.addAttribute("salaSeleccionada",
                salaService.findById(salaId));

        model.addAttribute("butacas",
                salaService.butacasDeSala(salaId));

        return "admin_fragments/salas :: listadoButacas";
    }
}
