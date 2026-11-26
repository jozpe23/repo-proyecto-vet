package com.veterinary.pet.dto;

import java.math.BigDecimal;

public record AtencionRequestDTO(
        Long idMascota,
        Long idCita,
        BigDecimal peso,
        String diagnostico,
        String tratamiento,
        String observaciones) {
}
