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
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;

@Controller
public class AdministracionWebController {

    private final CarteleraService carteleraService;
    private final PeliculaService peliculaService;
    private final SalaService salaService;

    public AdministracionWebController(
            CarteleraService carteleraService,
            PeliculaService peliculaService,
            SalaService salaService) {
        this.carteleraService = carteleraService;
        this.peliculaService = peliculaService;
        this.salaService = salaService;
    }

    // =========================================
    // PANEL PRINCIPAL
    // =========================================

    @GetMapping("/admin")
    public String administracion(HttpSession session) {

        if (SesionWeb.usuario(session) == null) {
            return "redirect:/";
        }

        if (!SesionWeb.esAdministrador(session)) {
            return "redirect:/cuenta";
        }

        return "administracion";
    }

    // =========================================
    // PELÍCULAS
    // =========================================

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

    // =========================================
    // SALAS
    // =========================================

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
            @RequestParam boolean esSubtitulada,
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
            @RequestParam boolean esSubtitulada,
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