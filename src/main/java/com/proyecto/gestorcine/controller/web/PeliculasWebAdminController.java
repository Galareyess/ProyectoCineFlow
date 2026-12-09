package com.proyecto.gestorcine.controller.web;

import com.proyecto.gestorcine.entity.Pelicula;
import com.proyecto.gestorcine.service.PeliculaService;
import jakarta.servlet.http.HttpSession;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;

@Controller
public class PeliculasWebAdminController {
    private final PeliculaService peliculaService;

    public  PeliculasWebAdminController(
            PeliculaService peliculaService) {
        this.peliculaService = peliculaService;
    }

    // MOSTRAR PELÍCULAS
    @GetMapping("/admin/peliculas")
    public String peliculas(Model model, HttpSession session) {

        if (!SesionWeb.esAdministrador(session)) {
            return "redirect:/";
        }

        model.addAttribute("peliculas", peliculaService.findAll());
        model.addAttribute("pelicula", new Pelicula());

        return "admin_fragments/peliculas :: peliculas";
    }

    // REGISTRAR PELÍCULA
    @PostMapping("/admin/peliculas")
    public String registrarPelicula(
            @ModelAttribute Pelicula pelicula,
            Model model,
            HttpSession session) {

        if (!SesionWeb.esAdministrador(session)) {
            return "redirect:/";
        }

        peliculaService.save(pelicula);

        model.addAttribute("peliculas", peliculaService.findAll());
        model.addAttribute("pelicula", new Pelicula());

        return "admin_fragments/peliculas :: peliculas";
    }

    // CARGAR PELÍCULA PARA EDITAR
    @GetMapping("/admin/peliculas/{id}/editar")
    public String editarPelicula(
            @PathVariable Integer id,
            Model model,
            HttpSession session) {

        if (!SesionWeb.esAdministrador(session)) {
            return "redirect:/";
        }

        model.addAttribute("pelicula", peliculaService.findById(id));

        return "admin_fragments/peliculas :: formularioEdicion";
    }

    // ACTUALIZAR PELÍCULA
    @PostMapping("/admin/peliculas/{id}/editar")
    public String actualizarPelicula(
            @PathVariable Integer id,
            @ModelAttribute Pelicula pelicula,
            Model model,
            HttpSession session) {

        if (!SesionWeb.esAdministrador(session)) {
            return "redirect:/";
        }

        peliculaService.findById(id);
        pelicula.setCodigoPelicula(id);
        peliculaService.save(pelicula);

        model.addAttribute("peliculas", peliculaService.findAll());
        model.addAttribute("pelicula", new Pelicula());

        return "admin_fragments/peliculas :: peliculas";
    }

    // ELIMINAR PELÍCULA
    @PostMapping("/admin/peliculas/{id}/eliminar")
    public String eliminarPelicula(
            @PathVariable Integer id,
            Model model,
            HttpSession session) {

        if (!SesionWeb.esAdministrador(session)) {
            return "redirect:/";
        }

        peliculaService.delete(id);

        model.addAttribute("peliculas", peliculaService.findAll());
        model.addAttribute("pelicula", new Pelicula());

        return "admin_fragments/peliculas :: peliculas";
    }
}
