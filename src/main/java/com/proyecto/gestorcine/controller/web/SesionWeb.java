package com.proyecto.gestorcine.controller.web;

import jakarta.servlet.http.HttpSession;

/*
 * Nombres de lo que guardamos en la sesion (HttpSession) y atajos para leerlo.
 * La sesion es una "cajita" que Spring guarda por cada navegador: sirve para
 * recordar quien inicio sesion y que tiene en el carrito entre pagina y pagina.
 */
final class SesionWeb {

    static final String USUARIO = "usuario";          // nombre de usuario logueado
    static final String TIPO = "tipoUsuario";         // "CLIENTE" o "ADMIN"
    static final String CARRITO = "carrito";          // Map<codigoProducto, cantidad>

    private SesionWeb() { }

    static String usuario(HttpSession session) {
        return (String) session.getAttribute(USUARIO);
    }

    static boolean esCliente(HttpSession session) {
        return usuario(session) != null && "CLIENTE".equals(session.getAttribute(TIPO));
    }
}
