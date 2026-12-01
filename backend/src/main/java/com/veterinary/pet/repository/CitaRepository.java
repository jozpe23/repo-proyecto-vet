package com.veterinary.pet.repository;

import java.util.Optional;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;

import com.veterinary.pet.entity.Cita;
import jakarta.persistence.LockModeType;

public interface CitaRepository extends JpaRepository<Cita, Long> {
    List<Cita> findAllByOrderByFechaHoraAsc();

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    Optional<Cita> findByIdCita(Long idCita);
}
