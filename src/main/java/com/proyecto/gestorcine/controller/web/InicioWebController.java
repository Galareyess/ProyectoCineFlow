package com.proyecto.gestorcine.controller.web;

import com.proyecto.gestorcine.entity.Pelicula;
import com.proyecto.gestorcine.service.CarteleraService;
import com.proyecto.gestorcine.service.PeliculaService;
import lombok.AllArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

import java.util.Comparator;

@Controller
@AllArgsConstructor
public class InicioWebController {

    private final PeliculaService peliculaService;
    private final CarteleraService carteleraService;

    // GET /  ->  templates/index.html
    @GetMapping("/")
    public String inicio(Model model) {
        // "Estrenos" = las 4 ultimas peliculas cargadas
        model.addAttribute("estrenos", peliculaService.findAll().stream()
                .sorted(Comparator.comparing(Pelicula::getCodigoPelicula).reversed())
                .limit(4)
                .toList());
        model.addAttribute("proximasFunciones", carteleraService.proximasFunciones().stream()
                .limit(6)
                .toList());
        return "index";
    }
}
