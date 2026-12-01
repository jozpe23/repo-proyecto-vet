package com.veterinary.pet.controller;

import java.util.List;
import java.util.Map;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import com.veterinary.pet.dto.VentaCatalogosDTO;
import com.veterinary.pet.dto.VentaRequestDTO;
import com.veterinary.pet.dto.VentaResponseDTO;
import com.veterinary.pet.service.VentaService;

@RestController
@RequestMapping("/ventas")
public class VentaController {

    private final VentaService ventaService;

    public VentaController(VentaService ventaService) {
        this.ventaService = ventaService;
    }

    @GetMapping
    public ResponseEntity<List<VentaResponseDTO>> listar() {
        return ResponseEntity.ok(ventaService.listarVentas());
    }

    @GetMapping("/catalogos")
    public ResponseEntity<VentaCatalogosDTO> catalogos() {
        return ResponseEntity.ok(ventaService.obtenerCatalogos());
    }

    @PostMapping
    public ResponseEntity<VentaResponseDTO> registrar(@RequestBody VentaRequestDTO datos,
            Authentication autenticacion) {
        VentaResponseDTO venta = ventaService.registrarVenta(datos, autenticacion.getName());
        return ResponseEntity.status(HttpStatus.CREATED).body(venta);
    }

    @PutMapping("/{id}")
    public ResponseEntity<VentaResponseDTO> actualizar(@PathVariable Long id, @RequestBody VentaRequestDTO datos) {
        return ResponseEntity.ok(ventaService.actualizarVenta(id, datos));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<?> eliminar(@PathVariable Long id) {
        return ResponseEntity.status(HttpStatus.CONFLICT)
                .body(Map.of("error", "Las ventas se conservan en el historial. Usa la opción Anular"));
    }
}
