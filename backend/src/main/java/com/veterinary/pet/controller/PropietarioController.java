package com.veterinary.pet.controller;

import java.util.List;
import java.util.Map;
import java.util.NoSuchElementException;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import com.veterinary.pet.dto.PropietarioRequestDTO;
import com.veterinary.pet.dto.PropietarioResponseDTO;
import com.veterinary.pet.service.PropietarioService;

@RestController
@RequestMapping("/propietarios")
public class PropietarioController {
    private final PropietarioService propietarioService;

    public PropietarioController(PropietarioService propietarioService) {
        this.propietarioService = propietarioService;
    }

    @GetMapping
    public List<PropietarioResponseDTO> listar() {
        return propietarioService.listar();
    }

    @PostMapping
    public ResponseEntity<PropietarioResponseDTO> registrar(@RequestBody PropietarioRequestDTO datos) {
        return ResponseEntity.status(HttpStatus.CREATED).body(propietarioService.registrar(datos));
    }

    @PutMapping("/{id}")
    public PropietarioResponseDTO actualizar(@PathVariable Long id, @RequestBody PropietarioRequestDTO datos) {
        return propietarioService.actualizar(id, datos);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> eliminar(@PathVariable Long id) {
        propietarioService.eliminar(id);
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
