package com.veterinary.pet.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;

import com.veterinary.pet.entity.Cita;
import com.veterinary.pet.entity.EstadoCita;

public interface CitaRepository extends JpaRepository<Cita, Long> {
    List<Cita> findAllByOrderByFechaHoraAsc();

    @Modifying
    @Query("UPDATE Cita c SET c.estado = :estado WHERE c.idCita = :id AND c.estado NOT IN :estados")
    int cambiarEstado(Long id, EstadoCita estado, List<EstadoCita> estados);
}
