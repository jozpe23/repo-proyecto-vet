package com.veterinary.pet.dto;


public record PropietarioRequestDTO(
        String nombre,
        String apellido,
        String documento,
        String telefono,
        String correo,
        String direccion) {
}
