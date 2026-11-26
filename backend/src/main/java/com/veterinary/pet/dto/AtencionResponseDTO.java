package com.veterinary.pet.dto;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public record AtencionResponseDTO(
        Long idAtencion,
        Long idMascota,
        Long idCita,
        BigDecimal peso,
        String diagnostico,
        String tratamiento,
        String observaciones,
        LocalDateTime fechaAtencion,
        String mascota,
        String veterinario) {
}
