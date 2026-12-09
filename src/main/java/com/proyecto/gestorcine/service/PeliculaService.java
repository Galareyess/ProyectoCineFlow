package com.proyecto.gestorcine.service;

import com.proyecto.gestorcine.entity.Genero;
import com.proyecto.gestorcine.entity.Pelicula;
import com.proyecto.gestorcine.repository.PeliculaRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class PeliculaService {
    private final PeliculaRepository repository;

    public PeliculaService(PeliculaRepository repository) {
        this.repository = repository;
    }

    public List<Pelicula> findAll() { return repository.findAll(); }

    public Pelicula findById(Integer id) {
        return repository.findById(id).orElseThrow(() -> new IllegalArgumentException("Pelicula no encontrada: " + id));
    }

    public Pelicula save(Pelicula pelicula) { return repository.save(pelicula); }

    public void delete(Integer id) { repository.deleteById(id); }

    // Filtro de la cartelera: por texto en el nombre y/o por genero (los dos opcionales)
    public List<Pelicula> buscar(String texto, Genero genero) {
        String q = (texto == null) ? "" : texto.trim().toLowerCase();
        return repository.findAll().stream()
                .filter(p -> genero == null || p.getGenero() == genero)
                .filter(p -> q.isEmpty() || p.getNombre().toLowerCase().contains(q))
                .toList();
    }
}
