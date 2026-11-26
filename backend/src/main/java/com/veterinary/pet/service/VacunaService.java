package com.veterinary.pet.service;

import java.util.List;
import java.util.NoSuchElementException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import com.veterinary.pet.dto.VacunaRequestDTO;
import com.veterinary.pet.dto.VacunaResponseDTO;
import com.veterinary.pet.entity.*;
import com.veterinary.pet.repository.*;

@Service
public class VacunaService {
    private final VacunaRepository vacunaRepository;

    public VacunaService(VacunaRepository vacunaRepository) {
        this.vacunaRepository = vacunaRepository;
    }

    public List<VacunaResponseDTO> listar() {
        return vacunaRepository.findAll().stream().map(this::convertirARespuesta).toList();
    }

    @Transactional
    public VacunaResponseDTO registrar(VacunaRequestDTO datos) {
        Vacuna vacuna = new Vacuna();
        asignarDatos(vacuna, datos);
        return convertirARespuesta(vacunaRepository.save(vacuna));
    }

    @Transactional
    public VacunaResponseDTO actualizar(Long id, VacunaRequestDTO datos) {
        Vacuna vacuna = buscar(id);
        asignarDatos(vacuna, datos);
        return convertirARespuesta(vacunaRepository.save(vacuna));
    }

    @Transactional
    public void eliminar(Long id) {
        vacunaRepository.delete(buscar(id));
    }

    private Vacuna buscar(Long id) {
        return vacunaRepository.findById(id).orElseThrow(() -> new NoSuchElementException("Registro no encontrado"));
    }

    private void asignarDatos(Vacuna vacuna, VacunaRequestDTO datos) {
        if (datos.nombre() == null || datos.nombre().isBlank()) {
            throw new IllegalArgumentException("Nombre es obligatorio");
        }
        if (datos.nombre() != null && datos.nombre().trim().length() > 120) {
            throw new IllegalArgumentException("Nombre supera 120 caracteres");
        }
        if (datos.descripcion() != null && datos.descripcion().trim().length() > 300) {
            throw new IllegalArgumentException("Descripción supera 300 caracteres");
        }
        vacuna.setNombre(datos.nombre().trim());
        vacuna.setDescripcion(datos.descripcion() == null || datos.descripcion().isBlank() ? null : datos.descripcion().trim());
    }

    private VacunaResponseDTO convertirARespuesta(Vacuna vacuna) {
        return new VacunaResponseDTO(vacuna.getIdVacuna(),
                vacuna.getNombre(),
                vacuna.getDescripcion());
    }

}
