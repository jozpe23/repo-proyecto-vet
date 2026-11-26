package com.veterinary.pet.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import com.veterinary.pet.entity.Vacuna;

public interface VacunaRepository extends JpaRepository<Vacuna, Long> {
}
