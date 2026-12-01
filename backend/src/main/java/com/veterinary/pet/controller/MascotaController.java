package com.veterinary.pet.controller;

import java.util.List;
import java.util.Map;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import com.veterinary.pet.dto.MascotaRequestDTO;
import com.veterinary.pet.dto.MascotaResponseDTO;
import com.veterinary.pet.service.MascotaService;

@RestController
@RequestMapping("/mascotas")
public class MascotaController {
    private final MascotaService mascotaService;

    public MascotaController(MascotaService mascotaService) {
        this.mascotaService = mascotaService;
    }

    @GetMapping
    public List<MascotaResponseDTO> listar() {
        return mascotaService.listar();
    }

    @PostMapping
    public ResponseEntity<?> registrar(@RequestBody MascotaRequestDTO datos) {
        try {
            return ResponseEntity.status(HttpStatus.CREATED).body(mascotaService.registrar(datos));
        } catch (Exception error) {
            return ResponseEntity.badRequest().body(Map.of("error", "No se pudo registrar la mascota"));
        }
    }

    @PutMapping("/{id}")
    public ResponseEntity<?> actualizar(@PathVariable Long id, @RequestBody MascotaRequestDTO datos) {
        try {
            return ResponseEntity.ok(mascotaService.actualizar(id, datos));
        } catch (Exception error) {
            return ResponseEntity.badRequest().body(Map.of("error", "No se pudo actualizar la mascota"));
        }
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<?> eliminar(@PathVariable Long id) {
        try {
            mascotaService.eliminar(id);
            return ResponseEntity.noContent().build();
        } catch (Exception error) {
            return ResponseEntity.badRequest().body(Map.of("error", "No se pudo eliminar la mascota"));
        }
    }
}
