package com.veterinary.pet.dto;

import java.math.BigDecimal;

public record ProductoVentaDTO(Long idProducto, String nombre, BigDecimal precio, Integer stock) {
}
