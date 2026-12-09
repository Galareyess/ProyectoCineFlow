package com.proyecto.gestorcine.controller.web;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

@Controller
public class ContactoWebController {

    // GET /contacto  ->  templates/contacto.html
    @GetMapping("/contacto")
    public String contacto() {
        return "contacto";
    }

    /* HTMX: POST /contacto (nombre, correo, mensaje)
       Por ahora no se guarda: solo responde el mensaje de gracias.
       Si quieren guardarlo, aca iria el service que lo persista o lo mande por mail. */
    @PostMapping("/contacto")
    public String enviar(@RequestParam String nombre,
                         @RequestParam String correo,
                         @RequestParam String mensaje,
                         Model model) {
        model.addAttribute("nombre", nombre.trim());
        return "fragments/contacto :: gracias";
    }
}
