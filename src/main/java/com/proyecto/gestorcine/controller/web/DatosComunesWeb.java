package com.proyecto.gestorcine.controller.web;

import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import lombok.AllArgsConstructor;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.ModelAttribute;

/*
 * Se ejecuta ANTES de cada metodo de los controllers de controller.web
 * y agrega al Model lo que necesitan TODAS las paginas (el header):
 *   usuarioActual   -> nombre del usuario logueado, o null
 *   carrito, cantidadCarrito, totalCarrito -> datos del carrito del candy
 */
@AllArgsConstructor
@ControllerAdvice(basePackages = "com.proyecto.gestorcine.controller.web")
public class DatosComunesWeb {

    private final CarritoWeb carritoWeb;

    @ModelAttribute
    public void datosComunes(Model model, HttpSession session) {
        model.addAttribute("usuarioActual", SesionWeb.usuario(session));
        model.addAttribute("rolUsuario", session.getAttribute(SesionWeb.TIPO));
        carritoWeb.agregarAlModelo(model, session);
    }

    /* Si un service tira IllegalArgumentException (ej: "Funcion no encontrada")
       mostramos la pagina templates/error.html en vez de un JSON. */
    @ExceptionHandler(IllegalArgumentException.class)
    public String noEncontrado(IllegalArgumentException ex, Model model, HttpServletResponse response) {
        response.setStatus(HttpServletResponse.SC_NOT_FOUND);
        model.addAttribute("status", 404);
        model.addAttribute("message", ex.getMessage());
        return "error";
    }
}
