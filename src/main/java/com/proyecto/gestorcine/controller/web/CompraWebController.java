package com.proyecto.gestorcine.controller.web;

import com.proyecto.gestorcine.dto.DatosTarjeta;
import com.proyecto.gestorcine.entity.Butaca;
import com.proyecto.gestorcine.entity.Cliente;
import com.proyecto.gestorcine.entity.DetalleProducto;
import com.proyecto.gestorcine.entity.Funcion;
import com.proyecto.gestorcine.entity.Producto;
import com.proyecto.gestorcine.entity.Reserva;
import com.proyecto.gestorcine.entity.Ticket;
import com.proyecto.gestorcine.service.CarteleraService;
import com.proyecto.gestorcine.service.ComboService;
import com.proyecto.gestorcine.service.SalaService;
import com.proyecto.gestorcine.service.VentaService;
import jakarta.servlet.http.HttpSession;
import lombok.AllArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;

@Controller
@AllArgsConstructor
public class CompraWebController {

    private static final int MAX_BUTACAS = 8;

    private final CarteleraService carteleraService;
    private final SalaService salaService;
    private final ComboService comboService;
    private final VentaService ventaService;
    private final CarritoWeb carritoWeb;

    // GET /compra?funcion=5  ->  templates/compra.html
    @GetMapping("/compra")
    public String compra(@RequestParam Integer funcion, HttpSession session, Model model) {
        Funcion f = carteleraService.findById(funcion);   // si no existe -> pagina de error

        // Butacas agrupadas por fila: {'A' -> [A1, A2...], 'B' -> [...]}
        // butacasDeSala ya viene ordenado por fila y numero; LinkedHashMap respeta ese orden.
        Map<Character, List<Butaca>> filas = salaService.butacasDeSala(f.getSala().getNumeroSala())
                .stream()
                .collect(Collectors.groupingBy(Butaca::getFila, LinkedHashMap::new, Collectors.toList()));

        // Número corrido de cada butaca en toda la sala (1, 2, 3... 60) para mostrar en el mapa.
        // Recorre las filas en orden (A, B, C...) y dentro de cada fila por número.
        Map<Integer, Integer> numeroCorrido = new HashMap<>();
        int numero = 1;
        for (List<Butaca> fila : filas.values()) {
            for (Butaca b : fila) {
                numeroCorrido.put(b.getId(), numero++);
            }
        }
        model.addAttribute("numeroCorrido", numeroCorrido);

        model.addAttribute("funcion", f);
        model.addAttribute("filas", filas);
        model.addAttribute("productos", comboService.findAll());
        model.addAttribute("precioEntrada", VentaService.PRECIO_ENTRADA);
        model.addAttribute("esCliente", SesionWeb.esCliente(session));
        model.addAttribute("ocupadas", ventaService.butacasOcupadas(funcion));
        return "compra";
    }

    /* HTMX: POST /compra/resumen  (funcion, butacas=12&butacas=13)
       Calcula el total EN EL SERVIDOR: entradas + candy del carrito. */
    @PostMapping("/compra/resumen")
    public String resumen(@RequestParam Integer funcion,
                          @RequestParam(required = false) List<Integer> butacas,
                          HttpSession session, Model model) {
        List<Integer> elegidas = (butacas == null) ? List.of() : butacas;
        List<LineaResumen> lineas = new ArrayList<>();

        if (!elegidas.isEmpty()) {
            Funcion f = carteleraService.findById(funcion);
            // Mismo número corrido que en el mapa: la posición de la butaca en la sala (B1 = 11)
            // butacasDeSala viene ordenado por fila y número, igual que el mapa.
            List<Butaca> butacasSala = salaService.butacasDeSala(f.getSala().getNumeroSala());
            List<String> numeros = new ArrayList<>();
            for (int i = 0; i < butacasSala.size(); i++) {
                Butaca b = butacasSala.get(i);
                if (elegidas.contains(b.getId())) {
                    numeros.add(b.getFila() + "-" + (i + 1));   // ej: "B-11"
                }
            }
            String codigos = String.join(", ", numeros);
            BigDecimal subtotal = BigDecimal.valueOf((long) VentaService.PRECIO_ENTRADA * elegidas.size());
            lineas.add(new LineaResumen(elegidas.size() + " entrada(s)", codigos, subtotal));
        }
        lineas.addAll(carritoWeb.lineas(session));

        model.addAttribute("lineas", lineas);
        model.addAttribute("cantidadButacas", elegidas.size());
        model.addAttribute("total", lineas.stream()
                .map(LineaResumen::getSubtotal)
                .reduce(BigDecimal.ZERO, BigDecimal::add));
        return "fragments/compra :: resumen";
    }

    /* HTMX: POST /compra/pagar
       Arma la Reserva igual que la manda el front por la API (VentaRequest)
       y usa el MISMO VentaService: valida butacas, cobra y descuenta stock.
       Si algo falla devolvemos el fragmento de error con codigo 200,
       porque HTMX no muestra las respuestas con codigo de error (4xx/5xx). */
    @PostMapping("/compra/pagar")
    public String pagar(@RequestParam Integer funcion,
                        @RequestParam(required = false) List<Integer> butacas,
                        @RequestParam String tarjetaNumero,
                        @RequestParam String tarjetaTitular,
                        @RequestParam String tarjetaVencimiento,
                        @RequestParam String tarjetaCvv,
                        HttpSession session, Model model) {
        if (!SesionWeb.esCliente(session)) {
            model.addAttribute("error", "Para comprar tenés que iniciar sesión con una cuenta de cliente.");
            return "fragments/compra :: error";
        }
        if (butacas == null || butacas.isEmpty()) {
            model.addAttribute("error", "Elegí al menos una butaca.");
            return "fragments/compra :: error";
        }
        if (butacas.size() > MAX_BUTACAS) {
            model.addAttribute("error", "Podés elegir hasta " + MAX_BUTACAS + " butacas por compra.");
            return "fragments/compra :: error";
        }

        // Cliente: alcanza con el usuario, VentaService lo busca en la base
        Cliente cliente = new Cliente();
        cliente.setUsuario(SesionWeb.usuario(session));
        Reserva reserva = new Reserva(null, cliente, LocalDateTime.now());

        // Un ticket por butaca (funcion y butaca solo con el id; el service los completa)
        Funcion funcionRef = new Funcion();
        funcionRef.setCodigoFuncion(funcion);
        for (Integer idButaca : butacas) {
            Butaca butacaRef = new Butaca();
            butacaRef.setId(idButaca);
            Ticket ticket = new Ticket();
            ticket.setFuncion(funcionRef);
            ticket.setButaca(butacaRef);
            reserva.agregarTicket(ticket);
        }

        // Candy del carrito (el service pone el precio real de cada producto)
        for (Map.Entry<Integer, Integer> item : carritoWeb.obtener(session).entrySet()) {
            Producto productoRef = new Producto();
            productoRef.setCodigoProducto(item.getKey());
            reserva.agregarDetalleProducto(new DetalleProducto(productoRef, item.getValue(), null));
        }

        DatosTarjeta tarjeta = new DatosTarjeta();
        tarjeta.setNumero(tarjetaNumero.trim());
        tarjeta.setTitular(tarjetaTitular.trim());
        tarjeta.setVencimiento(tarjetaVencimiento.trim());
        tarjeta.setCvv(tarjetaCvv.trim());

        try {
            Reserva guardada = ventaService.save(reserva, tarjeta);
            carritoWeb.vaciar(session);
            carritoWeb.agregarAlModelo(model, session);   // contador del header en 0
            model.addAttribute("reserva", guardada);
            return "fragments/compra :: exito";
        } catch (IllegalArgumentException e) {
            // "Pago rechazado", "La butaca C-4 ya esta ocupada", "Stock insuficiente..."
            model.addAttribute("error", e.getMessage());
            return "fragments/compra :: error";
        }
    }
}
