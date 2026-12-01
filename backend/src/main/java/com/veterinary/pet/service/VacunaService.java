package com.veterinary.pet.service;

import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;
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

    public VacunaResponseDTO registrar(VacunaRequestDTO datos) {
        Vacuna vacuna = new Vacuna();
        asignarDatos(vacuna, datos);
        return convertirARespuesta(vacunaRepository.save(vacuna));
    }

    public VacunaResponseDTO actualizar(Long id, VacunaRequestDTO datos) {
        Vacuna vacuna = buscar(id);
        asignarDatos(vacuna, datos);
        return convertirARespuesta(vacunaRepository.save(vacuna));
    }

    public void eliminar(Long id) {
        vacunaRepository.delete(buscar(id));
    }

    private Vacuna buscar(Long id) {
        return vacunaRepository.findById(id).orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Registro no encontrado"));
    }

    private void asignarDatos(Vacuna vacuna, VacunaRequestDTO datos) {
        if (datos.nombre() == null || datos.nombre().isBlank()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Ingresa el nombre de la vacuna");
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
