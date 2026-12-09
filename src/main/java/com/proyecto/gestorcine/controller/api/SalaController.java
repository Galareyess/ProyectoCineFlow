package com.proyecto.gestorcine.controller.api;

import com.proyecto.gestorcine.entity.Butaca;
import com.proyecto.gestorcine.entity.Sala;
import com.proyecto.gestorcine.service.SalaService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/salas")
public class SalaController {
    private final SalaService service;

    public SalaController(SalaService service) { this.service = service; }

    @GetMapping
    public List<Sala> all() { return service.findAll(); }

    @GetMapping("/{id}")
    public Sala one(@PathVariable Integer id) { return service.findById(id); }

//nuevo modificado
    @PutMapping("/{id}")
    public Sala update(@PathVariable Integer id, @Valid @RequestBody Sala sala) {
        service.findById(id);
        sala.setNumeroSala(id);
        return service.save(sala);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable Integer id) { service.delete(id); }

    // --- Butacas ---
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public Sala create(@Valid @RequestBody Sala sala,
                       @RequestParam(defaultValue = "10") int asientosPorFila) {
        return service.crear(sala, asientosPorFila);
    }

    @GetMapping("/{id}/butacas")
    public List<Butaca> butacas(@PathVariable Integer id) {
        return service.butacasDeSala(id);
    }}