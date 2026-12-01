package com.veterinary.pet.controller;

import java.util.List;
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
}
