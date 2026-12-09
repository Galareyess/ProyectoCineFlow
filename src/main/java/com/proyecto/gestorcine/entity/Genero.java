package com.proyecto.gestorcine.entity;

/*
 * Cada valor tiene una etiqueta para mostrar en pantalla ("Ciencia ficcion"
 * en vez de CIENCIA_FICCION). En la base y en el JSON se sigue guardando
 * el nombre del enum (ACCION, DRAMA...), asi que no cambia nada de la API.
 */
public enum Genero {
    ACCION("Acción"),
    COMEDIA("Comedia"),
    DRAMA("Drama"),
    TERROR("Terror"),
    CIENCIA_FICCION("Ciencia ficción"),
    ANIMACION("Animación"),
    ROMANCE("Romance"),
    SUSPENSO("Suspenso"),
    MUSICAL("Musical");

    private final String etiqueta;

    Genero(String etiqueta) {
        this.etiqueta = etiqueta;
    }

    public String getEtiqueta() {
        return etiqueta;
    }
}
