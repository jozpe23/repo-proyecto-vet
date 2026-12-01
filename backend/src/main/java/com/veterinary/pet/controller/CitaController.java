package com.veterinary.pet.controller;

import java.util.List;
import java.util.Map;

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
    public ResponseEntity<?> registrar(@RequestBody CitaRequestDTO datos,
            Authentication autenticacion) {
        try {
            return ResponseEntity.status(HttpStatus.CREATED).body(citaService.registrarCita(datos, autenticacion.getName()));
        } catch (Exception error) {
            return ResponseEntity.badRequest().body(Map.of("error", "No se pudo registrar la cita"));
        }
    }

    @PutMapping("/{id}")
    public ResponseEntity<?> actualizar(@PathVariable Long id, @RequestBody CitaRequestDTO datos) {
        try {
            return ResponseEntity.ok(citaService.actualizarCita(id, datos));
        } catch (Exception error) {
            return ResponseEntity.badRequest().body(Map.of("error", "No se pudo actualizar la cita"));
        }
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<?> eliminar(@PathVariable Long id) {
        try {
            citaService.eliminarCita(id);
            return ResponseEntity.noContent().build();
        } catch (Exception error) {
            return ResponseEntity.badRequest().body(Map.of("error", "No se pudo eliminar la cita"));
        }
    }
}
