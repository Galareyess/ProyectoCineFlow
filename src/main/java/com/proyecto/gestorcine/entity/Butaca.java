package com.proyecto.gestorcine.entity;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Table(name = "butacas",
        uniqueConstraints = @UniqueConstraint(name = "uk_butaca_sala_fila_numero",
                columnNames = {"sala_id", "fila", "numero"}))
@Getter @Setter @NoArgsConstructor
public class Butaca {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id")
    private Integer id;

    @JsonIgnore
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "sala_id")
    private Sala sala;

    @Column(name = "fila", length = 1)
    private char fila;

    @Column(name = "numero")
    private int numero;

    // true = ocupada, false = libre
    @Column(name = "estado")
    private boolean estado;

    @JsonCreator(mode = JsonCreator.Mode.DISABLED)
    public Butaca(Sala sala, char fila, int numero) {
        this.sala = sala;
        this.fila = fila;
        this.numero = numero;
        this.estado = false;
    }

    public void ocupar()  { this.estado = true; }
    public void liberar() { this.estado = false; }

    // Lo que ve el cliente: "A-2"
    public String getCodigo() { return fila + "-" + numero; }

    @Override
    public String toString() { return getCodigo(); }
}