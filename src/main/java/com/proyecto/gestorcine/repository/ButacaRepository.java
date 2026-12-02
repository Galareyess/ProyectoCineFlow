package com.proyecto.gestorcine.repository;

import com.proyecto.gestorcine.entity.Butaca;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface ButacaRepository extends JpaRepository<Butaca, Integer> {
    List<Butaca> findBySalaNumeroSalaOrderByFilaAscNumeroAsc(Integer numeroSala);
}