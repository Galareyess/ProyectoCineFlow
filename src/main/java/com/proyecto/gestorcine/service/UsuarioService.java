package com.proyecto.gestorcine.service;

import java.util.List;
import com.proyecto.gestorcine.entity.Administrador;
import com.proyecto.gestorcine.entity.Cliente;
import com.proyecto.gestorcine.entity.Usuario;
import com.proyecto.gestorcine.repository.AdministradorRepository;
import com.proyecto.gestorcine.repository.ClienteRepository;
import com.proyecto.gestorcine.repository.UsuarioRepository;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

@Service
public class UsuarioService {

    @Value("${cineflow.admin-padre}")
    private String usuarioAdminPadre;

    private final UsuarioRepository repository;
    private final ClienteRepository clienteRepository;
    private final AdministradorRepository administradorRepository;

    public UsuarioService(
            UsuarioRepository repository,
            ClienteRepository clienteRepository,
            AdministradorRepository administradorRepository) {
        this.repository = repository;
        this.clienteRepository = clienteRepository;
        this.administradorRepository = administradorRepository;
    }

    // REGISTRAR CLIENTE
    public Cliente registrarCliente(Cliente cliente) {
        if (repository.existsById(cliente.getUsuario())) {
            throw new IllegalArgumentException(
                    "Ya existe un usuario con ese nombre."
            );
        }
        return clienteRepository.save(cliente);
    }

    // REGISTRAR ADMINISTRADOR
    public Administrador registrarAdministrador(Administrador administrador) {
        if (administrador.getUsuario().equals(usuarioAdminPadre)) {
            throw new IllegalArgumentException(
                    "Ese nombre está reservado para el administrador principal."
            );
        }
        if (repository.existsById(administrador.getUsuario())) {
            throw new IllegalArgumentException(
                    "Ya existe un usuario con ese nombre."
            );
        }
        return administradorRepository.save(administrador);
    }

    // LISTAR ADMINISTRADORES
    public List<Administrador> listarAdministradores() {
        return administradorRepository.findAll();
    }

    // ELIMINAR ADMINISTRADOR
    public void eliminarAdministrador(String usuario) {
        if (usuario.equals(usuarioAdminPadre)) {
            throw new IllegalArgumentException(
                    "No se puede eliminar al administrador principal."
            );
        }
        Administrador administrador = administradorRepository.findById(usuario)
                .orElseThrow(() -> new IllegalArgumentException(
                        "Administrador no encontrado."
                ));
        administradorRepository.delete(administrador);
    }

    // INICIAR SESIÓN
    public String iniciarSesion(String usuario, int contrasena) {
        Usuario u = repository.findById(usuario)
                .orElseThrow(() -> new IllegalArgumentException(
                        "Usuario o contraseña incorrectos."
                ));
        if (u.getContrasena() != contrasena) {
            throw new IllegalArgumentException(
                    "Usuario o contraseña incorrectos."
            );
        }
        if (u instanceof Administrador) {
            if (u.getUsuario().equals(usuarioAdminPadre)) {
                return "ADMIN_PADRE";
            }
            return "ADMIN";
        }
        return "CLIENTE";
    }

    // BUSCAR CLIENTE
    public Cliente findClienteById(String usuario) {
        return clienteRepository.findById(usuario)
                .orElseThrow(() -> new IllegalArgumentException(
                        "Cliente no encontrado: " + usuario
                ));
    }
}