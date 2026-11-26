package com.veterinary.pet.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import com.veterinary.pet.entity.Vacunacion;

public interface VacunacionRepository extends JpaRepository<Vacunacion, Long> {
    java.util.List<Vacunacion> findAllByOrderByFechaAplicacionDesc();
}
