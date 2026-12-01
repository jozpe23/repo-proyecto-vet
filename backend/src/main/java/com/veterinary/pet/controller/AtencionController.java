package com.veterinary.pet.controller;

import java.util.List;
import java.util.Map;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
import com.veterinary.pet.dto.AtencionRequestDTO;
import com.veterinary.pet.dto.AtencionResponseDTO;
import com.veterinary.pet.service.AtencionService;

@RestController
@RequestMapping("/atenciones")
public class AtencionController {
    private final AtencionService atencionService;

    public AtencionController(AtencionService atencionService) {
        this.atencionService = atencionService;
    }

    @GetMapping
    public List<AtencionResponseDTO> listar() {
        return atencionService.listar();
    }

    @PostMapping
    public ResponseEntity<?> registrar(@RequestBody AtencionRequestDTO datos, Authentication autenticacion) {
        try {
            return ResponseEntity.status(HttpStatus.CREATED).body(atencionService.registrar(datos, autenticacion.getName()));
        } catch (Exception error) {
            return ResponseEntity.badRequest().body(Map.of("error", "No se pudo registrar la atención"));
        }
    }
}
