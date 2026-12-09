package com.proyecto.gestorcine.controller.web;

import java.math.BigDecimal;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.Value;

/*
 * Una linea del resumen de la compra, por ejemplo:
 *   descripcion = "2 entrada(s)"   detalle = "C-4, C-5"   subtotal = 10000
 * Tiene getters porque Thymeleaf los usa: ${linea.descripcion}
 */

@Value   //clase inmutable
public class LineaResumen {

    private final String descripcion;
    private final String detalle;
    private final BigDecimal subtotal;
}