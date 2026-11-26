package com.veterinary.pet.dto;

import java.math.BigDecimal;
import java.time.LocalDate;
import com.veterinary.pet.entity.SexoMascota;
import com.veterinary.pet.entity.EstadoMascota;

public record MascotaResponseDTO(
        Long idMascota,
        String nombre,
        String especie,
        String raza,
        SexoMascota sexo,
        LocalDate fechaNacimiento,
        BigDecimal peso,
        EstadoMascota estado,
        Long idPropietario,
        String propietario) {
}
