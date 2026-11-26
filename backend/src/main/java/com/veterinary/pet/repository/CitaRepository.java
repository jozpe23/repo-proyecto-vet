package com.veterinary.pet.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.veterinary.pet.entity.Cita;

public interface CitaRepository extends JpaRepository<Cita, Long> {
    List<Cita> findAllByOrderByFechaHoraAsc();

    @org.springframework.data.jpa.repository.Lock(jakarta.persistence.LockModeType.PESSIMISTIC_WRITE)
    @org.springframework.data.jpa.repository.Query("SELECT c FROM Cita c WHERE c.idCita = :id")
    java.util.Optional<Cita> buscarParaAtender(@org.springframework.data.repository.query.Param("id") Long id);
}
