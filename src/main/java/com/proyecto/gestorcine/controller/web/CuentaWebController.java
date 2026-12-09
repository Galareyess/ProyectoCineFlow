package com.proyecto.gestorcine.controller.web;

import com.proyecto.gestorcine.entity.Butaca;
import com.proyecto.gestorcine.entity.Cliente;
import com.proyecto.gestorcine.entity.Reserva;
import com.proyecto.gestorcine.entity.Ticket;
import com.proyecto.gestorcine.service.UsuarioService;
import com.proyecto.gestorcine.service.VentaService;
import jakarta.servlet.http.HttpSession;
import lombok.AllArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseBody;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.web.bind.annotation.RequestHeader;
import com.proyecto.gestorcine.service.SalaService;

import java.util.*;

@Controller
@AllArgsConstructor
public class CuentaWebController {

    private final UsuarioService usuarioService;
    private final VentaService ventaService;
    private final SalaService salaService;

    // HTMX: el link "Iniciar sesión" del menú pide el pop-up de login
    @GetMapping("/cuenta/modal/login")
    public String modalLogin() {
        return "fragments/cuenta :: modal-login";
    }

    // HTMX: el link "Registrate" del pop-up pide el pop-up de registro
    @GetMapping("/cuenta/modal/registro")
    public String modalRegistro() {
        return "fragments/cuenta :: modal-registro";
    }

    // GET /cuenta  ->  login y registro, o "Mis compras" si hay sesion
    @GetMapping("/cuenta")
    public String cuenta(HttpSession session, Model model) {
        String usuario = SesionWeb.usuario(session);
        List<Reserva> reservas = SesionWeb.esCliente(session)
                ? ventaService.reservasDeCliente(usuario)
                : List.of();
        model.addAttribute("reservas", reservas);

        // Etiqueta de cada butaca con el mismo número corrido que el mapa (ej: "B-11").
        // 1. Juntamos las salas que aparecen en las reservas (sin repetir)
        Set<Integer> salas = new HashSet<>();
        for (Reserva r : reservas) {
            for (Ticket t : r.getTickets()) {
                salas.add(t.getButaca().getSala().getNumeroSala());
            }
        }
        // 2. Numeramos las butacas de cada sala en orden (A1 = 1 ... B1 = 11 ...)
        Map<Integer, String> etiquetasButacas = new HashMap<>();
        for (Integer numeroSala : salas) {
            List<Butaca> butacasSala = salaService.butacasDeSala(numeroSala);
            for (int i = 0; i < butacasSala.size(); i++) {
                Butaca b = butacasSala.get(i);
                etiquetasButacas.put(b.getId(), b.getFila() + "-" + (i + 1));
            }
        }
        model.addAttribute("etiquetasButacas", etiquetasButacas);

        return "cuenta";
    }
    /* POST /cuenta/login
    Sirve para los dos formularios: el de la página /cuenta (comun) y el del pop-up (HTMX).
    HTMX agrega el header "HX-Request" a sus pedidos, asi sabemos de donde vino. */
    @PostMapping("/cuenta/login")
    public String login(@RequestParam String usuario, @RequestParam String contrasena,
                        @RequestHeader(value = "HX-Request", required = false) String htmx,
                        HttpSession session, Model model, HttpServletResponse response) {
        try {
            String tipo = usuarioService.iniciarSesion(usuario.trim(), Integer.parseInt(contrasena));
            session.setAttribute(SesionWeb.USUARIO, usuario.trim());
            session.setAttribute(SesionWeb.TIPO, tipo);
            if (htmx != null) {
                if ("ADMIN".equals(tipo) || "ADMIN_PADRE".equals(tipo)) {
                    response.setHeader("HX-Redirect", "/admin");
                } else {
                    response.setHeader("HX-Refresh", "true");
                }
                return "fragments/cuenta :: modal-login";
            }
            if ("ADMIN".equals(tipo) || "ADMIN_PADRE".equals(tipo)) {
                return "redirect:/admin";
            }
            return "redirect:/cuenta";
        } catch (NumberFormatException e) {
            model.addAttribute("errorLogin", "La contraseña tiene que ser solo números.");
        } catch (IllegalArgumentException e) {
            model.addAttribute("errorLogin", e.getMessage());
        }
        // Si fallo: en el pop-up se vuelve a mostrar con el error; si no, la pagina /cuenta
        return (htmx != null) ? "fragments/cuenta :: modal-login" : "cuenta";
    }

    // POST /cuenta/registro  (pagina /cuenta o pop-up)
    @PostMapping("/cuenta/registro")
    public String registro(@RequestParam String usuario, @RequestParam String dni,
                           @RequestParam String contrasena,
                           @RequestHeader(value = "HX-Request", required = false) String htmx,
                           Model model) {
        try {
            Cliente cliente = new Cliente();
            cliente.setUsuario(usuario.trim());
            cliente.setDni(dni.trim());
            cliente.setContrasena(Integer.parseInt(contrasena));
            usuarioService.registrarCliente(cliente);
            model.addAttribute("mensajeRegistro", "Cuenta creada. Ya podés iniciar sesión.");
            // Pop-up: si salio bien, pasa al pop-up de login con el mensaje de exito
            return (htmx != null) ? "fragments/cuenta :: modal-login" : "cuenta";
        } catch (NumberFormatException e) {
            model.addAttribute("errorRegistro", "La contraseña tiene que ser solo números.");
        } catch (IllegalArgumentException e) {
            model.addAttribute("errorRegistro", e.getMessage());
        }
        return (htmx != null) ? "fragments/cuenta :: modal-registro" : "cuenta";
    }

    // POST /cuenta/salir  ->  borra la sesion (usuario y carrito)
    @PostMapping("/cuenta/salir")
    public String salir(HttpSession session) {
        session.invalidate();
        return "redirect:/";
    }

    /* HTMX: DELETE /cuenta/reservas/7  (boton "Cancelar reserva" con hx-confirm)
       Responde vacio con 200: como el boton tiene hx-target="closest .reserva"
       y hx-swap="outerHTML", la tarjeta se reemplaza por "nada" y desaparece. */
    @DeleteMapping("/cuenta/reservas/{id}")
    @ResponseBody
    public ResponseEntity<String> cancelar(@PathVariable Integer id, HttpSession session) {
        Reserva reserva = ventaService.findById(id);
        boolean esSuya = SesionWeb.esCliente(session)
                && reserva.getCliente().getUsuario().equals(SesionWeb.usuario(session));
        if (!esSuya) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).build();   // solo el dueño la cancela
        }
        ventaService.cancelar(id);
        return ResponseEntity.ok("");
    }
}
