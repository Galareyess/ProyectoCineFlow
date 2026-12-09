package com.proyecto.gestorcine.entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Positive;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Table(name = "peliculas")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class Pelicula {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "codigo_pelicula")
    private Integer codigoPelicula;


    @Column(name = "nombre", nullable = false, length = 150)
    private String nombre;

    @Enumerated(EnumType.STRING)
    @Column(name = "genero", length = 20)
    private Genero genero;


    @Column(name = "duracion")
    private int duracion;

    @Column(name = "director", length = 100)
    private String director;

    @Column(name = "actores_principales", length = 255)
    private String actoresPrincipales;

    @Column(name = "sinopsis", length = 2000)
    private String sinopsis;

    // Nombre del archivo de la foto en src/main/resources/static/img (ej: "soul.jpeg").
    // Puede quedar vacio: el front muestra un degradé en su lugar.
    @Column(name = "imagen", length = 100)
    private String imagen;
}
