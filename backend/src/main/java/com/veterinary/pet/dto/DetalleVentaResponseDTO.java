package com.veterinary.pet.dto;

import java.math.BigDecimal;

public record DetalleVentaResponseDTO(Long idProducto, String producto, Integer cantidad, BigDecimal precioUnitario) {
}
