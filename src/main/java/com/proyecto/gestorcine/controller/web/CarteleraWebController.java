package com.proyecto.gestorcine.controller.web;

import com.proyecto.gestorcine.entity.Genero;
import com.proyecto.gestorcine.service.CarteleraService;
import com.proyecto.gestorcine.service.PeliculaService;
import lombok.AllArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestParam;

@Controller
@AllArgsConstructor
public class CarteleraWebController {

    private final PeliculaService peliculaService;
    private final CarteleraService carteleraService;

    // GET /cartelera  ->  pag completa con todas las peliculas
    @GetMapping("/cartelera")
    public String cartelera(Model model) {
        model.addAttribute("peliculas", peliculaService.findAll());
        return "cartelera";
    }

    /* HTMX: GET /cartelera/peliculas?q=soul&genero=ANIMACION
       Devuelve SOLO la lista (fragmento), no la pag entera.
       Si eligen "Todas", geenero llega vacio y Spring lo convierte en null. */
    @GetMapping("/cartelera/peliculas")
    public String filtrar(@RequestParam(required = false) String q,
                          @RequestParam(required = false) Genero genero,
                          Model model) {
        model.addAttribute("peliculas", peliculaService.buscar(q, genero));
        return "fragments/peliculas :: lista";
    }

    // GET /peliculas/5  ->  detalle de la pelicula con sus proximas funciones
    @GetMapping("/peliculas/{id}")
    public String pelicula(@PathVariable Integer id, Model model) {
        try {
            model.addAttribute("pelicula", peliculaService.findById(id));
            model.addAttribute("funciones", carteleraService.funcionesDePelicula(id));
        } catch (IllegalArgumentException e) {
            model.addAttribute("pelicula", null);   // la plantilla muestra "No encontramos esa pelicula"
        }
        return "pelicula";
    }
}
