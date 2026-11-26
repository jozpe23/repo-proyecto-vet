package com.veterinary.pet.dto;

import java.time.LocalDate;

public record VacunacionRequestDTO(
        Long idMascota,
        Long idVacuna,
        LocalDate fechaAplicacion,
        LocalDate proximaDosis,
        String lote,
        String observaciones) {
}
