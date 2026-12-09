package com.proyecto.gestorcine.service;

import com.proyecto.gestorcine.entity.Funcion;
import com.proyecto.gestorcine.entity.Pelicula;
import com.proyecto.gestorcine.entity.Sala;
import com.proyecto.gestorcine.repository.FuncionRepository;
import com.proyecto.gestorcine.repository.PeliculaRepository;
import com.proyecto.gestorcine.repository.SalaRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.Comparator;
import java.util.List;

@Service
public class CarteleraService {

    private final FuncionRepository repository;
    private final PeliculaRepository peliculaRepository;
    private final SalaRepository salaRepository;

    public CarteleraService(
            FuncionRepository repository,
            PeliculaRepository peliculaRepository,
            SalaRepository salaRepository) {

        this.repository = repository;
        this.peliculaRepository = peliculaRepository;
        this.salaRepository = salaRepository;
    }

    public List<Funcion> findAll() {
        return repository.findAll().stream()
                .sorted(Comparator.comparing(Funcion::getHorario))
                .toList();
    }

    public Funcion findById(Integer id) {
        return repository.findById(id)
                .orElseThrow(() ->
                        new IllegalArgumentException("Funcion no encontrada: " + id));
    }

    @Transactional
    public Funcion save(Funcion funcion) {

        Pelicula pelicula = peliculaRepository.findById(
                funcion.getPelicula().getCodigoPelicula()
        ).orElseThrow(() ->
                new IllegalArgumentException("Pelicula no encontrada."));

        Sala sala = salaRepository.findById(
                funcion.getSala().getNumeroSala()
        ).orElseThrow(() ->
                new IllegalArgumentException("Sala no encontrada."));

        if (funcion.getHorario() == null) {
            throw new IllegalArgumentException("Debe indicar una fecha y horario.");
        }

        if (funcion.getHorario().isBefore(LocalDateTime.now())) {
            throw new IllegalArgumentException(
                    "No se puede programar una funcion en una fecha/hora pasada."
            );
        }

        validarDisponibilidad(funcion, pelicula, sala);

        funcion.setPelicula(pelicula);
        funcion.setSala(sala);

        return repository.save(funcion);
    }

    private void validarDisponibilidad(
            Funcion funcion,
            Pelicula pelicula,
            Sala sala) {

        LocalDateTime inicioNuevo = funcion.getHorario();

        // La duración de Pelicula se interpreta en minutos.
        LocalDateTime finNuevo = inicioNuevo.plusMinutes(pelicula.getDuracion());

        List<Funcion> funciones = repository.findAll();

        for (Funcion existente : funciones) {

            // Al editar, no comparar la función consigo misma.
            if (funcion.getCodigoFuncion() != null
                    && funcion.getCodigoFuncion().equals(
                    existente.getCodigoFuncion())) {
                continue;
            }

            // Solo comprobar funciones de la misma sala.
            if (!existente.getSala().getNumeroSala().equals(
                    sala.getNumeroSala())) {
                continue;
            }

            if (existente.getHorario() == null) {
                continue;
            }

            LocalDateTime inicioExistente = existente.getHorario();

            int duracionExistente =
                    existente.getPelicula().getDuracion();

            LocalDateTime finExistente =
                    inicioExistente.plusMinutes(duracionExistente);

            boolean seSuperponen =
                    inicioNuevo.isBefore(finExistente)
                            && finNuevo.isAfter(inicioExistente);

            if (seSuperponen) {
                throw new IllegalArgumentException(
                        "La sala ya tiene una funcion programada en ese horario."
                );
            }
        }
    }

    public void delete(Integer id) {
        repository.deleteById(id);
    }

    // Funciones que todavía no empezaron, ordenadas por horario.
    public List<Funcion> proximasFunciones() {

        LocalDateTime ahora = LocalDateTime.now();

        return repository.findAll().stream()
                .filter(f -> f.getHorario() != null
                        && f.getHorario().isAfter(ahora))
                .sorted(Comparator.comparing(Funcion::getHorario))
                .toList();
    }

    // Próximas funciones de una película.
    public List<Funcion> funcionesDePelicula(Integer codigoPelicula) {

        return proximasFunciones().stream()
                .filter(f -> f.getPelicula().getCodigoPelicula()
                        .equals(codigoPelicula))
                .toList();
    }
}
