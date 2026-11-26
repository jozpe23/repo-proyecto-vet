package com.veterinary.pet.service;

import java.util.List;
import java.util.NoSuchElementException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import com.veterinary.pet.dto.MascotaRequestDTO;
import com.veterinary.pet.dto.MascotaResponseDTO;
import com.veterinary.pet.entity.*;
import com.veterinary.pet.repository.*;

@Service
public class MascotaService {
    private final MascotaRepository mascotaRepository;
    private final PropietarioRepository propietarioRepository;

    public MascotaService(MascotaRepository mascotaRepository,
            PropietarioRepository propietarioRepository) {
        this.mascotaRepository = mascotaRepository;
        this.propietarioRepository = propietarioRepository;
    }

    public List<MascotaResponseDTO> listar() {
        return mascotaRepository.findAll().stream().map(this::convertirARespuesta).toList();
    }

    @Transactional
    public MascotaResponseDTO registrar(MascotaRequestDTO datos) {
        Mascota mascota = new Mascota();
        asignarDatos(mascota, datos);
        return convertirARespuesta(mascotaRepository.save(mascota));
    }

    @Transactional
    public MascotaResponseDTO actualizar(Long id, MascotaRequestDTO datos) {
        Mascota mascota = buscar(id);
        asignarDatos(mascota, datos);
        return convertirARespuesta(mascotaRepository.save(mascota));
    }

    @Transactional
    public void eliminar(Long id) {
        mascotaRepository.delete(buscar(id));
    }

    private Mascota buscar(Long id) {
        return mascotaRepository.findById(id).orElseThrow(() -> new NoSuchElementException("Registro no encontrado"));
    }

    private void asignarDatos(Mascota mascota, MascotaRequestDTO datos) {
        if (datos.nombre() == null || datos.nombre().isBlank()) {
            throw new IllegalArgumentException("Nombre es obligatorio");
        }
        if (datos.nombre() != null && datos.nombre().trim().length() > 100) {
            throw new IllegalArgumentException("Nombre supera 100 caracteres");
        }
        if (datos.especie() == null || datos.especie().isBlank()) {
            throw new IllegalArgumentException("Especie es obligatorio");
        }
        if (datos.especie() != null && datos.especie().trim().length() > 50) {
            throw new IllegalArgumentException("Especie supera 50 caracteres");
        }
        if (datos.raza() != null && datos.raza().trim().length() > 100) {
            throw new IllegalArgumentException("Raza supera 100 caracteres");
        }
        if (datos.peso() != null && (datos.peso().compareTo(java.math.BigDecimal.valueOf(0.01)) < 0 || datos.peso().compareTo(java.math.BigDecimal.valueOf(9999.99)) > 0 || datos.peso().scale() > 2)) {
            throw new IllegalArgumentException("Peso (kg) está fuera del rango permitido o tiene más de dos decimales");
        }
        if (datos.estado() == null) {
            throw new IllegalArgumentException("Estado es obligatorio");
        }
        if (datos.idPropietario() == null) {
            throw new IllegalArgumentException("Propietario es obligatorio");
        }
        if (datos.fechaNacimiento() != null && datos.fechaNacimiento().isAfter(java.time.LocalDate.now())) {
            throw new IllegalArgumentException("La fecha de nacimiento no puede ser futura");
        }
        mascota.setNombre(datos.nombre().trim());
        mascota.setEspecie(datos.especie().trim());
        mascota.setRaza(datos.raza() == null || datos.raza().isBlank() ? null : datos.raza().trim());
        mascota.setSexo(datos.sexo());
        mascota.setFechaNacimiento(datos.fechaNacimiento());
        mascota.setPeso(datos.peso());
        mascota.setEstado(datos.estado());
        mascota.setPropietario(propietarioRepository.findById(datos.idPropietario())
                .orElseThrow(() -> new IllegalArgumentException("Propietario no disponible")));
    }

    private MascotaResponseDTO convertirARespuesta(Mascota mascota) {
        return new MascotaResponseDTO(mascota.getIdMascota(),
                mascota.getNombre(),
                mascota.getEspecie(),
                mascota.getRaza(),
                mascota.getSexo(),
                mascota.getFechaNacimiento(),
                mascota.getPeso(),
                mascota.getEstado(),
                mascota.getPropietario().getIdPropietario(),
                mascota.getPropietario().getNombre() + " " + mascota.getPropietario().getApellido());
    }

}
