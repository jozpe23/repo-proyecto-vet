package com.veterinary.pet.controller;

import java.util.List;
import java.util.Map;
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
    public ResponseEntity<?> registrar(@RequestBody VacunaRequestDTO datos) {
        try {
            return ResponseEntity.status(HttpStatus.CREATED).body(vacunaService.registrar(datos));
        } catch (Exception error) {
            return ResponseEntity.badRequest().body(Map.of("error", "No se pudo registrar la vacuna"));
        }
    }

    @PutMapping("/{id}")
    public ResponseEntity<?> actualizar(@PathVariable Long id, @RequestBody VacunaRequestDTO datos) {
        try {
            return ResponseEntity.ok(vacunaService.actualizar(id, datos));
        } catch (Exception error) {
            return ResponseEntity.badRequest().body(Map.of("error", "No se pudo actualizar la vacuna"));
        }
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<?> eliminar(@PathVariable Long id) {
        try {
            vacunaService.eliminar(id);
            return ResponseEntity.noContent().build();
        } catch (Exception error) {
            return ResponseEntity.badRequest().body(Map.of("error", "No se pudo eliminar la vacuna"));
        }
    }
}
