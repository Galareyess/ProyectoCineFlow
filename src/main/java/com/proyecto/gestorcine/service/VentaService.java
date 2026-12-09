package com.proyecto.gestorcine.service;

import com.proyecto.gestorcine.dto.DatosTarjeta;
import com.proyecto.gestorcine.entity.Butaca;
import com.proyecto.gestorcine.entity.Cliente;
import com.proyecto.gestorcine.entity.DetalleProducto;
import com.proyecto.gestorcine.entity.Funcion;
import com.proyecto.gestorcine.entity.Producto;
import com.proyecto.gestorcine.entity.Reserva;
import com.proyecto.gestorcine.entity.Ticket;
import com.proyecto.gestorcine.repository.ButacaRepository;
import com.proyecto.gestorcine.repository.ClienteRepository;
import com.proyecto.gestorcine.repository.FuncionRepository;
import com.proyecto.gestorcine.repository.ReservaRepository;
import com.proyecto.gestorcine.repository.TicketRepository;
import java.math.BigDecimal;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

@Service
public class VentaService {
    // Publico para que el resumen de la compra (front) muestre el mismo precio
    public static final int PRECIO_ENTRADA = 5000;
    private final ReservaRepository repository;
    private final TicketRepository ticketRepository;
    private final ButacaRepository butacaRepository;
    private final ClienteRepository clienteRepository;
    private final FuncionRepository funcionRepository;
    private final PagoService pagoService;
    private final ComboService comboService;

    public VentaService(ReservaRepository repository, TicketRepository ticketRepository, ButacaRepository butacaRepository,
                        ClienteRepository clienteRepository, FuncionRepository funcionRepository, PagoService pagoService,
                        ComboService comboService) {
        this.repository = repository;
        this.ticketRepository = ticketRepository;
        this.butacaRepository = butacaRepository;
        this.clienteRepository = clienteRepository;
        this.funcionRepository = funcionRepository;
        this.pagoService = pagoService;
        this.comboService = comboService;
    }

    public List<Reserva> findAll() { return repository.findAll(); }

    public Reserva findById(Integer id) {
        return repository.findById(id).orElseThrow(() -> new IllegalArgumentException("Reserva no encontrada: " + id));
    }

    public List<Ticket> findAllTickets() { return ticketRepository.findAll(); }

    public List<Reserva> reservasDeCliente(String usuario) {
        return repository.findByClienteUsuarioOrderByFechaCompraDesc(usuario);
    }

    @Transactional
    public Reserva save(Reserva reserva, DatosTarjeta tarjeta) {
        Cliente cliente = clienteRepository.findById(reserva.getCliente().getUsuario())
                .orElseThrow(() -> new IllegalArgumentException("Cliente no encontrado."));
        reserva.setCliente(cliente);

        if (reserva.getTickets() == null || reserva.getTickets().isEmpty()) {
            throw new IllegalArgumentException("La reserva necesita al menos un ticket (butaca).");
        }

        for (Ticket t : reserva.getTickets()) {
            Funcion funcion = funcionRepository.findById(t.getFuncion().getCodigoFuncion())
                    .orElseThrow(() -> new IllegalArgumentException("Funcion no encontrada."));
            Butaca butaca = butacaRepository.findById(t.getButaca().getId())
                    .orElseThrow(() -> new IllegalArgumentException("Butaca no encontrada."));
            // La butaca tiene que ser de la sala donde se da la función
            if (!butaca.getSala().getNumeroSala().equals(funcion.getSala().getNumeroSala())) {
                throw new IllegalArgumentException("La butaca " + butaca + " no pertenece a la sala de la funcion.");
            }
            // Ocupada = ya hay un ticket de ESTA función con esta butaca
            if (ticketRepository.existsByFuncionCodigoFuncionAndButacaId(funcion.getCodigoFuncion(), butaca.getId())) {
                throw new IllegalArgumentException("La butaca " + butaca + " ya esta ocupada para esta funcion.");
            }
            t.setFuncion(funcion);
            t.setButaca(butaca);
            t.setReserva(reserva);
            /*El backend establece el precio de forma automatica al estar como constante*/
            t.setPrecio(PRECIO_ENTRADA);
        }

        if (reserva.getDetallesProducto() != null) {
            for (DetalleProducto detalle : reserva.getDetallesProducto()) {
                Producto producto = comboService.findById(detalle.getProducto().getCodigoProducto());
                detalle.setProducto(producto);
                detalle.setPrecioUnitario(producto.getPrecio());
                detalle.setReserva(reserva);
            }
        }

        BigDecimal total = BigDecimal.ZERO;

        for (Ticket t : reserva.getTickets()) {
            total = total.add(BigDecimal.valueOf(t.getPrecio()));
        }

        if (reserva.getDetallesProducto() != null) {
            for (DetalleProducto detalle : reserva.getDetallesProducto()) {
                BigDecimal subtotal = detalle.getPrecioUnitario()
                        .multiply(BigDecimal.valueOf(detalle.getCantidad()));
                total = total.add(subtotal);
            }
        }

        if(!pagoService.procesarPago(tarjeta, total)){
            throw new IllegalArgumentException("Pago rechazado");
        }

        Reserva guardada = repository.save(reserva);

        if (guardada.getDetallesProducto() != null) {
            for (DetalleProducto detalle : guardada.getDetallesProducto()) {
                comboService.descontarStock(detalle.getProducto().getCodigoProducto(), detalle.getCantidad());
            }
        }

        return guardada;
    }

    @Transactional
    public void cancelar(Integer id) {
        Reserva reserva = findById(id);

        if (reserva.getDetallesProducto() != null) {
            for (DetalleProducto detalle : reserva.getDetallesProducto()) {
                comboService.reponerStock(detalle.getProducto().getCodigoProducto(), detalle.getCantidad());
            }
        }
        repository.delete(reserva);
    }

    // Ids de las butacas vendidas para una función
    public Set<Integer> butacasOcupadas(Integer codigoFuncion) {
        return ticketRepository.findByFuncionCodigoFuncion(codigoFuncion).stream()
                .map(t -> t.getButaca().getId())
                .collect(Collectors.toSet());
    }

}