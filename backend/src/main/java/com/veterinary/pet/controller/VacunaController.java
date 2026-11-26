package com.veterinary.pet.controller;

import java.util.List;
import java.util.Map;
import java.util.NoSuchElementException;
import org.springframework.dao.DataIntegrityViolationException;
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

    @ExceptionHandler(NoSuchElementException.class)
    public ResponseEntity<Map<String, String>> noEncontrado(NoSuchElementException error) {
        return ResponseEntity.status(HttpStatus.NOT_FOUND).body(Map.of("error", error.getMessage()));
    }

    @ExceptionHandler(IllegalArgumentException.class)
    public ResponseEntity<Map<String, String>> datosInvalidos(IllegalArgumentException error) {
        return ResponseEntity.badRequest().body(Map.of("error", error.getMessage()));
    }

    @ExceptionHandler(DataIntegrityViolationException.class)
    public ResponseEntity<Map<String, String>> conflicto() {
        return ResponseEntity.status(HttpStatus.CONFLICT)
                .body(Map.of("error", "El registro está duplicado o tiene datos relacionados."));
    }

}
