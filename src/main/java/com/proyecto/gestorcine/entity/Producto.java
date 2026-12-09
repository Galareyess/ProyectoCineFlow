package com.proyecto.gestorcine.entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;

@Entity
@Table(name = "productos")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class Producto {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "codigo_producto")
    private Integer codigoProducto;


    @Column(name = "nombre", nullable = false, length = 100)
    private String nombre;


    @Column(name = "precio", nullable = false, precision = 10, scale = 2)
    private BigDecimal precio;

    @Column(name = "stock")
    private int stock;

    // Nombre del archivo de la foto en src/main/resources/static/img (ej: "soul.jpeg").
    // Puede quedar vacio: el front muestra un degradé en su lugar.
    @Column(name = "imagen", length = 100)
    private String imagen;
}
