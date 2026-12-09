package com.proyecto.gestorcine.controller.web;

import com.proyecto.gestorcine.entity.Producto;
import com.proyecto.gestorcine.service.ComboService;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import lombok.AllArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;

@Controller
@AllArgsConstructor
public class CandyWebController {

    private final ComboService comboService;
    private final CarritoWeb carritoWeb;


    // GET /candy  ->  templates/candy.html
    @GetMapping("/candy")
    public String candy(Model model) {
        model.addAttribute("productos", comboService.findAll());
        return "candy";
    }

    // HTMX: boton "+" de una tarjeta de producto
    @PostMapping("/carrito/{id}/sumar")
    public String sumar(@PathVariable Integer id, HttpSession session,
                        Model model, HttpServletResponse response) {
        Producto producto = comboService.findById(id);
        carritoWeb.sumar(session, producto);
        return responderCarrito(producto, session, model, response);
    }

    // HTMX: boton "−" de una tarjeta de producto
    @PostMapping("/carrito/{id}/restar")
    public String restar(@PathVariable Integer id, HttpSession session,
                         Model model, HttpServletResponse response) {
        Producto producto = comboService.findById(id);
        carritoWeb.restar(session, producto);
        return responderCarrito(producto, session, model, response);
    }

    // HTMX: el resumen "Tu pedido" se vuelve a pedir cuando cambia el carrito
    @GetMapping("/carrito/resumen")
    public String resumen() {
        return "fragments/candy :: resumen";
    }

    /* Respuesta comun de "+" y "−":
       1. Volvemos a poner los datos del carrito en el Model: el @ControllerAdvice
          los calculo ANTES de que sumaramos o restaramos.
       2. HX-Trigger avisa al navegador "carrito-actualizado", y los resumenes
          de Candy y Compra se recalculan solos.
       3. Devolvemos la tarjeta actualizada + el contador del header (oob). */
    private String responderCarrito(Producto producto, HttpSession session,
                                    Model model, HttpServletResponse response) {
        carritoWeb.agregarAlModelo(model, session);
        model.addAttribute("producto", producto);
        response.setHeader("HX-Trigger", "carrito-actualizado");
        return "fragments/candy :: respuesta-carrito";
    }
}
