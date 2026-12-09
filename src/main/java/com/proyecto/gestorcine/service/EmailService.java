package com.proyecto.gestorcine.service;

import com.proyecto.gestorcine.dto.ContactoRequest;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Service;

@Service
public class EmailService {

    private final JavaMailSender mailSender;

    @Value("${correo.destinatario}")
    private String destinatario;

    public EmailService(JavaMailSender mailSender) {
        this.mailSender = mailSender;
    }

    public void enviarContacto(ContactoRequest contacto) {

        SimpleMailMessage mensaje = new SimpleMailMessage();

        mensaje.setTo(destinatario);
        mensaje.setSubject("Nuevo mensaje de contacto - CineFlow");

        mensaje.setText(
                "Nombre: " + contacto.getNombre() +
                        "\nCorreo: " + contacto.getCorreo() +
                        "\n\nMensaje:\n" + contacto.getMensaje()
        );

        mailSender.send(mensaje);
    }
}