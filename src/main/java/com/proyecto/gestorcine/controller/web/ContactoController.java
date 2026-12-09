package com.proyecto.gestorcine.controller.web;

import com.proyecto.gestorcine.dto.ContactoRequest;
import com.proyecto.gestorcine.service.EmailService;

import jakarta.validation.Valid;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/contacto")
public class ContactoController {

    private final EmailService emailService;

    public ContactoController(EmailService emailService) {
        this.emailService = emailService;
    }

    @PostMapping
    public ResponseEntity<String> enviarContacto(
            @Valid @RequestBody ContactoRequest contacto) {

        emailService.enviarContacto(contacto);

        return ResponseEntity.ok("Mensaje enviado correctamente");
    }
}