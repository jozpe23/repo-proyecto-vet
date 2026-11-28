package com.veterinary.pet.service;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.NoSuchElementException;
import org.springframework.stereotype.Service;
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

    public MascotaResponseDTO registrar(MascotaRequestDTO datos) {
        Mascota mascota = new Mascota();
        asignarDatos(mascota, datos);
        return convertirARespuesta(mascotaRepository.save(mascota));
    }

    public MascotaResponseDTO actualizar(Long id, MascotaRequestDTO datos) {
        Mascota mascota = buscar(id);
        asignarDatos(mascota, datos);
        return convertirARespuesta(mascotaRepository.save(mascota));
    }

    public void eliminar(Long id) {
        mascotaRepository.delete(buscar(id));
    }

    private Mascota buscar(Long id) {
        return mascotaRepository.findById(id).orElseThrow(() -> new NoSuchElementException("Registro no encontrado"));
    }

    private void asignarDatos(Mascota mascota, MascotaRequestDTO datos) {
        if (datos.nombre() == null || datos.nombre().isBlank()
                || datos.especie() == null || datos.especie().isBlank()) {
            throw new IllegalArgumentException("Ingresa el nombre y la especie");
        }
        BigDecimal peso = datos.peso();
        if (peso != null && peso.signum() <= 0) {
            throw new IllegalArgumentException("El peso debe ser mayor que cero");
        }
        if (datos.estado() == null || datos.idPropietario() == null) {
            throw new IllegalArgumentException("Selecciona el estado y el propietario");
        }
        if (datos.fechaNacimiento() != null && datos.fechaNacimiento().isAfter(LocalDate.now())) {
            throw new IllegalArgumentException("La fecha de nacimiento no puede ser futura");
        }
        mascota.setNombre(datos.nombre().trim());
        mascota.setEspecie(datos.especie().trim());
        mascota.setRaza(datos.raza() == null || datos.raza().isBlank() ? null : datos.raza().trim());
        mascota.setSexo(datos.sexo());
        mascota.setFechaNacimiento(datos.fechaNacimiento());
        mascota.setPeso(peso);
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
