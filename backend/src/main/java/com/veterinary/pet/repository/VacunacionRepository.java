package com.veterinary.pet.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import com.veterinary.pet.entity.Vacunacion;

public interface VacunacionRepository extends JpaRepository<Vacunacion, Long> {
    List<Vacunacion> findAllByOrderByFechaAplicacionDesc();
}
