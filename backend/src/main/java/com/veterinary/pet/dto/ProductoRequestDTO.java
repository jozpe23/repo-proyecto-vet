package com.veterinary.pet.dto;

import java.math.BigDecimal;

public record ProductoRequestDTO(
        String codigo,
        String nombre,
        String descripcion,
        String categoria,
        BigDecimal precio,
        Integer stock,
        Boolean activo) {
}
