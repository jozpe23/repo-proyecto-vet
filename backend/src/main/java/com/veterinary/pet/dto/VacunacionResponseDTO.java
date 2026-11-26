package com.veterinary.pet.dto;

import java.time.LocalDate;

public record VacunacionResponseDTO(
        Long idVacunacion,
        Long idMascota,
        Long idVacuna,
        LocalDate fechaAplicacion,
        LocalDate proximaDosis,
        String lote,
        String observaciones,
        String mascota,
        String vacuna,
        String veterinario) {
}
