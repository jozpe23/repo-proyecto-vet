package com.veterinary.pet.dto;


public record PropietarioResponseDTO(
        Long idPropietario,
        String nombre,
        String apellido,
        String documento,
        String telefono,
        String correo,
        String direccion) {
}
