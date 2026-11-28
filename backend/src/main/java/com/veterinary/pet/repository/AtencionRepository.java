package com.veterinary.pet.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import com.veterinary.pet.entity.Atencion;

public interface AtencionRepository extends JpaRepository<Atencion, Long> {
    List<Atencion> findAllByOrderByFechaAtencionDesc();
}
