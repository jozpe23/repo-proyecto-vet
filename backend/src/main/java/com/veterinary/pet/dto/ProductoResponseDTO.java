package com.veterinary.pet.dto;

import java.math.BigDecimal;

public record ProductoResponseDTO(
        Long idProducto,
        String codigo,
        String nombre,
        String descripcion,
        String categoria,
        BigDecimal precio,
        Integer stock,
        Boolean activo) {
}
