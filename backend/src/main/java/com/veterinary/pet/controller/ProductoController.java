package com.veterinary.pet.controller;

import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import com.veterinary.pet.dto.ProductoRequestDTO;
import com.veterinary.pet.dto.ProductoResponseDTO;
import com.veterinary.pet.service.ProductoService;

@RestController
@RequestMapping("/productos")
public class ProductoController {
    private final ProductoService productoService;

    public ProductoController(ProductoService productoService) {
        this.productoService = productoService;
    }

    @GetMapping
    public List<ProductoResponseDTO> listar() {
        return productoService.listar();
    }

    @PostMapping
    public ResponseEntity<ProductoResponseDTO> registrar(@RequestBody ProductoRequestDTO datos) {
        return ResponseEntity.status(HttpStatus.CREATED).body(productoService.registrar(datos));
    }

    @PutMapping("/{id}")
    public ProductoResponseDTO actualizar(@PathVariable Long id, @RequestBody ProductoRequestDTO datos) {
        return productoService.actualizar(id, datos);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> eliminar(@PathVariable Long id) {
        productoService.eliminar(id);
        return ResponseEntity.noContent().build();
    }
}
