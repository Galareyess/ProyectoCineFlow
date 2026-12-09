package com.proyecto.gestorcine.controller.web;

import com.proyecto.gestorcine.entity.Producto;
import com.proyecto.gestorcine.service.ComboService;
import jakarta.servlet.http.HttpSession;
import lombok.AllArgsConstructor;
import org.springframework.stereotype.Component;
import org.springframework.ui.Model;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/*
 * El carrito del candy vive en la SESION del servidor (no en el navegador):
 *   Map<codigoProducto, cantidad>   ej: {3=2, 5=1}
 * Lo usan la pagina Candy, la pagina Compra y el header (contador).
 */
@Component
@AllArgsConstructor
public class CarritoWeb {

    private final ComboService comboService;


    @SuppressWarnings("unchecked")
    public Map<Integer, Integer> obtener(HttpSession session) {
        Map<Integer, Integer> carrito = (Map<Integer, Integer>) session.getAttribute(SesionWeb.CARRITO);
        if (carrito == null) {
            carrito = new LinkedHashMap<>();
            session.setAttribute(SesionWeb.CARRITO, carrito);
        }
        return carrito;
    }

    // Suma 1 sin pasarse del stock
    public void sumar(HttpSession session, Producto producto) {
        Map<Integer, Integer> carrito = obtener(session);
        int actual = carrito.getOrDefault(producto.getCodigoProducto(), 0);
        if (actual < producto.getStock()) {
            carrito.put(producto.getCodigoProducto(), actual + 1);
        }
    }

    // Resta 1; si llega a 0 lo saca del carrito
    public void restar(HttpSession session, Producto producto) {
        Map<Integer, Integer> carrito = obtener(session);
        int actual = carrito.getOrDefault(producto.getCodigoProducto(), 0);
        if (actual <= 1) {
            carrito.remove(producto.getCodigoProducto());
        } else {
            carrito.put(producto.getCodigoProducto(), actual - 1);
        }
    }

    public void vaciar(HttpSession session) {
        session.removeAttribute(SesionWeb.CARRITO);
    }

    public int cantidadTotal(HttpSession session) {
        return obtener(session).values().stream().mapToInt(Integer::intValue).sum();
    }

    /* Una linea por producto: "2 × Pochoclos", subtotal = precio * cantidad.
       Si un producto ya no existe (lo borraron), se saca del carrito. */
    public List<LineaResumen> lineas(HttpSession session) {
        List<LineaResumen> lineas = new ArrayList<>();
        Iterator<Map.Entry<Integer, Integer>> it = obtener(session).entrySet().iterator();
        while (it.hasNext()) {
            Map.Entry<Integer, Integer> item = it.next();
            try {
                Producto p = comboService.findById(item.getKey());
                BigDecimal subtotal = p.getPrecio().multiply(BigDecimal.valueOf(item.getValue()));
                lineas.add(new LineaResumen(item.getValue() + " × " + p.getNombre(), null, subtotal));
            } catch (IllegalArgumentException e) {
                it.remove();
            }
        }
        return lineas;
    }

    public BigDecimal total(HttpSession session) {
        return lineas(session).stream()
                .map(LineaResumen::getSubtotal)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    // Pone en el Model lo que usan el header y los resumenes
    public void agregarAlModelo(Model model, HttpSession session) {
        BigDecimal total = total(session);   // primero: limpia productos que ya no existen
        model.addAttribute("carrito", obtener(session));
        model.addAttribute("cantidadCarrito", cantidadTotal(session));
        model.addAttribute("totalCarrito", total);
    }
}
