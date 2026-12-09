package com.proyecto.gestorcine.controller.api;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.util.Map;

/*
 * Solo atiende a los @RestController de este paquete (controller.api).
 * Sin basePackages tambien atraparia los errores de las paginas
 * Thymeleaf (controller.web) y les responderia JSON en vez de HTML.
 */
@RestControllerAdvice(basePackages = "com.proyecto.gestorcine.controller.api")
public class ApiExceptionHandler {
    @ExceptionHandler(IllegalArgumentException.class)
    @ResponseStatus(HttpStatus.NOT_FOUND)
    public Map<String, String> notFound(IllegalArgumentException ex) {
        return Map.of("error", ex.getMessage());
    }
}
