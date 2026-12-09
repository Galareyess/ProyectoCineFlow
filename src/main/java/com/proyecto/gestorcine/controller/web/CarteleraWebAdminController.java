package com.proyecto.gestorcine.controller.web;

import com.proyecto.gestorcine.entity.Funcion;
import com.proyecto.gestorcine.entity.Pelicula;
import com.proyecto.gestorcine.entity.Sala;
import com.proyecto.gestorcine.service.CarteleraService;
import com.proyecto.gestorcine.service.PeliculaService;
import com.proyecto.gestorcine.service.SalaService;
import jakarta.servlet.http.HttpSession;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;

@Controller
public class CarteleraWebAdminController {
    private final CarteleraService carteleraService;
    private final PeliculaService peliculaService;
    private final SalaService salaService;

    public CarteleraWebAdminController(
            CarteleraService carteleraService,
            PeliculaService peliculaService,
            SalaService salaService) {
        this.carteleraService = carteleraService;
        this.peliculaService = peliculaService;
        this.salaService = salaService;
    }

    @GetMapping("/admin/cartelera")
    public String cartelera(Model model, HttpSession session) {
        if (!SesionWeb.esAdministrador(session)) return "redirect:/";

        cargarDatosCartelera(model);

        return "admin_fragments/cartelera :: cartelera";
    }

    @PostMapping("/admin/cartelera")
    public String registrarFuncion(
            @RequestParam Integer peliculaId,
            @RequestParam Integer salaId,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate fecha,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.TIME) LocalTime horario,
            @RequestParam(defaultValue = "false") boolean esSubtitulada,
            Model model,
            HttpSession session) {

        if (!SesionWeb.esAdministrador(session)) return "redirect:/";

        Funcion funcion = new Funcion();

        Pelicula pelicula = new Pelicula();
        pelicula.setCodigoPelicula(peliculaId);

        Sala sala = new Sala();
        sala.setNumeroSala(salaId);

        funcion.setPelicula(pelicula);
        funcion.setSala(sala);
        funcion.setHorario(LocalDateTime.of(fecha, horario));
        funcion.setEsSubtitulada(esSubtitulada);

        carteleraService.save(funcion);

        cargarDatosCartelera(model);

        return "admin_fragments/cartelera :: cartelera";
    }

    @GetMapping("/admin/cartelera/{id}/editar")
    public String editarFuncion(
            @PathVariable Integer id,
            Model model,
            HttpSession session) {

        if (!SesionWeb.esAdministrador(session)) return "redirect:/";

        cargarDatosCartelera(model);
        model.addAttribute("funcion", carteleraService.findById(id));

        return "admin_fragments/cartelera :: formularioFuncion";
    }

    @PostMapping("/admin/cartelera/{id}/editar")
    public String actualizarFuncion(
            @PathVariable Integer id,
            @RequestParam Integer peliculaId,
            @RequestParam Integer salaId,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate fecha,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.TIME) LocalTime horario,
            @RequestParam(defaultValue = "false") boolean esSubtitulada,
            Model model,
            HttpSession session) {

        if (!SesionWeb.esAdministrador(session)) return "redirect:/";

        Funcion funcion = carteleraService.findById(id);

        Pelicula pelicula = new Pelicula();
        pelicula.setCodigoPelicula(peliculaId);

        Sala sala = new Sala();
        sala.setNumeroSala(salaId);

        funcion.setPelicula(pelicula);
        funcion.setSala(sala);
        funcion.setHorario(LocalDateTime.of(fecha, horario));
        funcion.setEsSubtitulada(esSubtitulada);

        carteleraService.save(funcion);

        cargarDatosCartelera(model);

        return "admin_fragments/cartelera :: cartelera";
    }

    @PostMapping("/admin/cartelera/{id}/eliminar")
    public String eliminarFuncion(
            @PathVariable Integer id,
            Model model,
            HttpSession session) {

        if (!SesionWeb.esAdministrador(session)) return "redirect:/";

        carteleraService.delete(id);

        cargarDatosCartelera(model);

        return "admin_fragments/cartelera :: cartelera";
    }

    private void cargarDatosCartelera(Model model) {
        model.addAttribute("funciones", carteleraService.findAll());
        model.addAttribute("peliculas", peliculaService.findAll());
        model.addAttribute("salas", salaService.findAll());
        model.addAttribute("funcion", new Funcion());
    }
}
