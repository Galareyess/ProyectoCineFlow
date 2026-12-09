package com.proyecto.gestorcine.repository;

import com.proyecto.gestorcine.entity.Reserva;
import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

public interface ReservaRepository extends JpaRepository<Reserva, Integer> {

    // Reservas de un cliente, de la mas nueva a la mas vieja (pagina "Mi cuenta")
    List<Reserva> findByClienteUsuarioOrderByFechaCompraDesc(String usuario);
}
