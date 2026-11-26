package com.veterinary.pet.controller;

import java.util.List;
import java.util.Map;
import java.util.NoSuchElementException;
import org.springframework.dao.DataIntegrityViolationException;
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
    public ResponseEntity<MascotaResponseDTO> registrar(@RequestBody MascotaRequestDTO datos) {
        return ResponseEntity.status(HttpStatus.CREATED).body(mascotaService.registrar(datos));
    }

    @PutMapping("/{id}")
    public MascotaResponseDTO actualizar(@PathVariable Long id, @RequestBody MascotaRequestDTO datos) {
        return mascotaService.actualizar(id, datos);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> eliminar(@PathVariable Long id) {
        mascotaService.eliminar(id);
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
