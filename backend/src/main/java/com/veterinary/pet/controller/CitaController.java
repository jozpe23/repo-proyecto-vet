package com.veterinary.pet.controller;

import java.util.List;
import java.util.Map;
import java.util.NoSuchElementException;

import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import com.veterinary.pet.dto.CitaCatalogosDTO;
import com.veterinary.pet.dto.CitaRequestDTO;
import com.veterinary.pet.dto.CitaResponseDTO;
import com.veterinary.pet.service.CitaService;

@RestController
@RequestMapping("/citas")
public class CitaController {

    private final CitaService citaService;

    public CitaController(CitaService citaService) {
        this.citaService = citaService;
    }

    @GetMapping
    public ResponseEntity<List<CitaResponseDTO>> listar() {
        return ResponseEntity.ok(citaService.listarCitas());
    }

    @GetMapping("/catalogos")
    public ResponseEntity<CitaCatalogosDTO> catalogos() {
        return ResponseEntity.ok(citaService.obtenerCatalogos());
    }

    @PostMapping
    public ResponseEntity<CitaResponseDTO> registrar(@RequestBody CitaRequestDTO datos,
            Authentication autenticacion) {
        return ResponseEntity.status(HttpStatus.CREATED).body(citaService.registrarCita(datos, autenticacion.getName()));
    }

    @PutMapping("/{id}")
    public ResponseEntity<CitaResponseDTO> actualizar(@PathVariable Long id, @RequestBody CitaRequestDTO datos) {
        return ResponseEntity.ok(citaService.actualizarCita(id, datos));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> eliminar(@PathVariable Long id) {
        citaService.eliminarCita(id);
        return ResponseEntity.noContent().build();
    }

    @ExceptionHandler(IllegalArgumentException.class)
    public ResponseEntity<Map<String, String>> datoInvalido(IllegalArgumentException error) {
        return ResponseEntity.badRequest().body(Map.of("error", error.getMessage()));
    }

    @ExceptionHandler(NoSuchElementException.class)
    public ResponseEntity<Map<String, String>> noEncontrada(NoSuchElementException error) {
        return ResponseEntity.status(HttpStatus.NOT_FOUND).body(Map.of("error", error.getMessage()));
    }

    @ExceptionHandler(DataIntegrityViolationException.class)
    public ResponseEntity<Map<String, String>> conflicto() {
        return ResponseEntity.status(HttpStatus.CONFLICT)
                .body(Map.of("error", "La cita tiene registros asociados o datos inválidos"));
    }
}
