package com.proyecto.gestorcine.entity;

import jakarta.persistence.*;
import com.fasterxml.jackson.annotation.JsonIgnore;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Table(name = "tickets",                              //restriccion para q 2 personas no compren la misma butaca
        uniqueConstraints = @UniqueConstraint(
                name = "uk_ticket_funcion_butaca",
                columnNames = {"funcion_id", "butaca_id"}))
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class Ticket {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "codigo_ticket")
    private Integer codigoTicket;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "funcion_id", nullable = false)
    private Funcion funcion;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "butaca_id", nullable = false)
    private Butaca butaca;

    @Column(name = "precio")
    private int precio;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "reserva_id", nullable = false)

    @JsonIgnore
    private Reserva reserva;
}