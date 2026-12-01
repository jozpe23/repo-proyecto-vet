package com.veterinary.pet.controller;

import java.util.List;
import java.util.Map;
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
    public ResponseEntity<?> registrar(@RequestBody PropietarioRequestDTO datos) {
        try {
            return ResponseEntity.status(HttpStatus.CREATED).body(propietarioService.registrar(datos));
        } catch (Exception error) {
            return ResponseEntity.badRequest().body(Map.of("error", "No se pudo registrar el propietario"));
        }
    }

    @PutMapping("/{id}")
    public ResponseEntity<?> actualizar(@PathVariable Long id, @RequestBody PropietarioRequestDTO datos) {
        try {
            return ResponseEntity.ok(propietarioService.actualizar(id, datos));
        } catch (Exception error) {
            return ResponseEntity.badRequest().body(Map.of("error", "No se pudo actualizar el propietario"));
        }
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<?> eliminar(@PathVariable Long id) {
        try {
            propietarioService.eliminar(id);
            return ResponseEntity.noContent().build();
        } catch (Exception error) {
            return ResponseEntity.badRequest().body(Map.of("error", "No se pudo eliminar el propietario"));
        }
    }
}
