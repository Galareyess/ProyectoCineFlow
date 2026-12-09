package com.proyecto.gestorcine.service;

import com.proyecto.gestorcine.entity.Butaca;
import com.proyecto.gestorcine.entity.Sala;
import com.proyecto.gestorcine.repository.ButacaRepository;
import com.proyecto.gestorcine.repository.SalaRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class SalaService {

    private final SalaRepository repository;
    private final ButacaRepository butacaRepository;

    public SalaService(
            SalaRepository repository,
            ButacaRepository butacaRepository) {

        this.repository = repository;
        this.butacaRepository = butacaRepository;
    }

    public List<Sala> findAll() {
        return repository.findAll();
    }

    public Sala findById(Integer id) {
        return repository.findById(id)
                .orElseThrow(() ->
                        new IllegalArgumentException("Sala no encontrada: " + id));
    }

    public Sala save(Sala sala) {
        return repository.save(sala);
    }

    // CREAR SALA CON SUS BUTACAS
    @Transactional
    public Sala crear(Sala sala, int asientosPorFila) {

        if (asientosPorFila <= 0) {
            throw new IllegalArgumentException(
                    "asientosPorFila debe ser mayor a 0.");
        }

        if (sala.getCapacidad() < 2) {
            throw new IllegalArgumentException(
                    "La sala debe tener al menos 2 butacas.");
        }

        if (sala.getCapacidad() > asientosPorFila * 26) {
            throw new IllegalArgumentException(
                    "La capacidad supera las 26 filas (A-Z).");
        }

        Sala guardada = repository.save(sala);

        int restantes = guardada.getCapacidad();
        int accesiblesAsignadas = 0;
        char fila = 'A';

        while (restantes > 0) {

            int enFila = Math.min(asientosPorFila, restantes);

            for (int n = 1; n <= enFila; n++) {

                boolean accesible = accesiblesAsignadas < 2;

                Butaca butaca = new Butaca(
                        guardada,
                        fila,
                        n,
                        accesible
                );

                butacaRepository.save(butaca);

                if (accesible) {
                    accesiblesAsignadas++;
                }
            }

            restantes -= enFila;
            fila++;
        }

        return guardada;
    }

    // ELIMINAR SALA Y SUS BUTACAS
    @Transactional
    public void delete(Integer id) {
        butacaRepository.deleteAll(butacasDeSala(id));
        repository.deleteById(id);
    }

    // OBTENER BUTACAS DE UNA SALA
    public List<Butaca> butacasDeSala(Integer numeroSala) {
        findById(numeroSala);

        return butacaRepository
                .findBySalaNumeroSalaOrderByFilaAscNumeroAsc(numeroSala);
    }

    // CONFIGURAR DOS BUTACAS ACCESIBLES EN UNA SALA EXISTENTE
    @Transactional
    public void configurarButacasAccesibles(Integer numeroSala) {

        List<Butaca> butacas = butacasDeSala(numeroSala);

        if (butacas.size() < 2) {
            throw new IllegalArgumentException(
                    "La sala debe tener al menos 2 butacas.");
        }

        for (int i = 0; i < butacas.size(); i++) {
            butacas.get(i).setAccesible(i < 2);
        }

        butacaRepository.saveAll(butacas);
    }
}