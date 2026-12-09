package com.proyecto.gestorcine.controller.web;

import com.proyecto.gestorcine.dto.ContactoRequest;
import com.proyecto.gestorcine.service.EmailService;

import jakarta.validation.Valid;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.ModelAttribute;

@Controller
public class ContactoWebController {

    private final EmailService emailService;

    public ContactoWebController(EmailService emailService) {
        this.emailService = emailService;
    }

    @GetMapping("/contacto")
    public String contacto() {
        return "contacto";
    }

    @PostMapping("/contacto")
    public String enviar(
            @Valid @ModelAttribute ContactoRequest contacto,
            Model model) {

        System.out.println("========== CONTACTO RECIBIDO ==========");
        System.out.println("Nombre: " + contacto.getNombre());
        System.out.println("Correo: " + contacto.getCorreo());
        System.out.println("Mensaje: " + contacto.getMensaje());

        emailService.enviarContacto(contacto);

        System.out.println("========== CORREO ENVIADO ==========");

        model.addAttribute("nombre", contacto.getNombre().trim());

        return "fragments/contacto :: gracias";
    }
}