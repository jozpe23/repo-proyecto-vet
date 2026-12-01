package com.veterinary.pet.service;

import java.math.BigDecimal;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;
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
        return mascotaRepository.findById(id).orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Registro no encontrado"));
    }

    private void asignarDatos(Mascota mascota, MascotaRequestDTO datos) {
        if (datos.nombre() == null || datos.nombre().isBlank()
                || datos.especie() == null || datos.especie().isBlank()
                || datos.estado() == null || datos.idPropietario() == null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Completa los datos de la mascota");
        }
        BigDecimal peso = datos.peso();
        if (peso != null && peso.signum() <= 0) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "El peso debe ser mayor que cero");
        }
        mascota.setNombre(datos.nombre().trim());
        mascota.setEspecie(datos.especie().trim());
        mascota.setRaza(datos.raza() == null || datos.raza().isBlank() ? null : datos.raza().trim());
        mascota.setSexo(datos.sexo());
        mascota.setFechaNacimiento(datos.fechaNacimiento());
        mascota.setPeso(peso);
        mascota.setEstado(datos.estado());
        mascota.setPropietario(propietarioRepository.findById(datos.idPropietario())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.BAD_REQUEST, "Propietario no disponible")));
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
