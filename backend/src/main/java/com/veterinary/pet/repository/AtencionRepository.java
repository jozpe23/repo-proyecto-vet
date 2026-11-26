package com.veterinary.pet.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import com.veterinary.pet.entity.Atencion;

public interface AtencionRepository extends JpaRepository<Atencion, Long> {
    java.util.List<Atencion> findAllByOrderByFechaAtencionDesc();
    boolean existsByCita_IdCita(Long idCita);
}
