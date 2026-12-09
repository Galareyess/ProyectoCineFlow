package com.proyecto.gestorcine.repository;

import com.proyecto.gestorcine.entity.Ticket;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface TicketRepository extends JpaRepository<Ticket, Integer> {
    // ¿Esta butaca ya está vendida para esta función?
    boolean existsByFuncionCodigoFuncionAndButacaId(Integer codigoFuncion, Integer butacaId);

    // Todos los tickets vendidos de una función (para pintar el mapa de butacas)
    List<Ticket> findByFuncionCodigoFuncion(Integer codigoFuncion);
}
