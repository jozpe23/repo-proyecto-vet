package com.veterinary.pet.controller;

import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import com.veterinary.pet.dto.VacunaRequestDTO;
import com.veterinary.pet.dto.VacunaResponseDTO;
import com.veterinary.pet.service.VacunaService;

@RestController
@RequestMapping("/vacunas")
public class VacunaController {
    private final VacunaService vacunaService;

    public VacunaController(VacunaService vacunaService) {
        this.vacunaService = vacunaService;
    }

    @GetMapping
    public List<VacunaResponseDTO> listar() {
        return vacunaService.listar();
    }

    @PostMapping
    public ResponseEntity<VacunaResponseDTO> registrar(@RequestBody VacunaRequestDTO datos) {
        return ResponseEntity.status(HttpStatus.CREATED).body(vacunaService.registrar(datos));
    }

    @PutMapping("/{id}")
    public VacunaResponseDTO actualizar(@PathVariable Long id, @RequestBody VacunaRequestDTO datos) {
        return vacunaService.actualizar(id, datos);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> eliminar(@PathVariable Long id) {
        vacunaService.eliminar(id);
        return ResponseEntity.noContent().build();
    }
}
