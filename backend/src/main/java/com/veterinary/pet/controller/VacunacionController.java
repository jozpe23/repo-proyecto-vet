package com.veterinary.pet.controller;

import java.util.List;
import java.util.Map;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
import com.veterinary.pet.dto.VacunacionRequestDTO;
import com.veterinary.pet.dto.VacunacionResponseDTO;
import com.veterinary.pet.service.VacunacionService;

@RestController
@RequestMapping("/vacunaciones")
public class VacunacionController {
    private final VacunacionService vacunacionService;

    public VacunacionController(VacunacionService vacunacionService) {
        this.vacunacionService = vacunacionService;
    }

    @GetMapping
    public List<VacunacionResponseDTO> listar() {
        return vacunacionService.listar();
    }

    @PostMapping
    public ResponseEntity<VacunacionResponseDTO> registrar(@RequestBody VacunacionRequestDTO datos, Authentication autenticacion) {
        return ResponseEntity.status(HttpStatus.CREATED).body(vacunacionService.registrar(datos, autenticacion.getName()));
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
