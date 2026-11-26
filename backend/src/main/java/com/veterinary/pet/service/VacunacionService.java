package com.veterinary.pet.service;

import java.util.List;
import java.util.NoSuchElementException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import com.veterinary.pet.dto.VacunacionRequestDTO;
import com.veterinary.pet.dto.VacunacionResponseDTO;
import com.veterinary.pet.entity.*;
import com.veterinary.pet.repository.*;

@Service
public class VacunacionService {
    private final VacunacionRepository vacunacionRepository;
    private final MascotaRepository mascotaRepository;
    private final VacunaRepository vacunaRepository;
    private final UsuarioRepository usuarioRepository;

    public VacunacionService(VacunacionRepository vacunacionRepository,
            MascotaRepository mascotaRepository,
            VacunaRepository vacunaRepository,
            UsuarioRepository usuarioRepository) {
        this.vacunacionRepository = vacunacionRepository;
        this.mascotaRepository = mascotaRepository;
        this.vacunaRepository = vacunaRepository;
        this.usuarioRepository = usuarioRepository;
    }

    public List<VacunacionResponseDTO> listar() {
        return vacunacionRepository.findAllByOrderByFechaAplicacionDesc().stream().map(this::convertirARespuesta).toList();
    }

    @Transactional
    public VacunacionResponseDTO registrar(VacunacionRequestDTO datos, String correo) {
        Vacunacion vacunacion = new Vacunacion();
        asignarDatos(vacunacion, datos);
        vacunacion.setVeterinario(usuarioRepository.findByCorreo(correo)
                .orElseThrow(() -> new IllegalArgumentException("Veterinario no disponible")));
        return convertirARespuesta(vacunacionRepository.save(vacunacion));
    }

    private void asignarDatos(Vacunacion vacunacion, VacunacionRequestDTO datos) {
        if (datos.idMascota() == null) {
            throw new IllegalArgumentException("Mascota es obligatorio");
        }
        if (datos.idVacuna() == null) {
            throw new IllegalArgumentException("Vacuna es obligatorio");
        }
        if (datos.fechaAplicacion() == null) {
            throw new IllegalArgumentException("Fecha de aplicación es obligatorio");
        }
        if (datos.lote() != null && datos.lote().trim().length() > 100) {
            throw new IllegalArgumentException("Lote supera 100 caracteres");
        }
        if (datos.observaciones() != null && datos.observaciones().trim().length() > 500) {
            throw new IllegalArgumentException("Observaciones supera 500 caracteres");
        }
        if (datos.fechaAplicacion().isAfter(java.time.LocalDate.now())) {
            throw new IllegalArgumentException("La fecha de aplicación no puede ser futura");
        }
        if (datos.proximaDosis() != null && datos.proximaDosis().isBefore(datos.fechaAplicacion())) {
            throw new IllegalArgumentException("La próxima dosis no puede ser anterior a la aplicación");
        }
        vacunacion.setMascota(mascotaRepository.findById(datos.idMascota())
                .orElseThrow(() -> new IllegalArgumentException("Mascota no disponible")));
        vacunacion.setVacuna(vacunaRepository.findById(datos.idVacuna())
                .orElseThrow(() -> new IllegalArgumentException("Vacuna no disponible")));
        vacunacion.setFechaAplicacion(datos.fechaAplicacion());
        vacunacion.setProximaDosis(datos.proximaDosis());
        vacunacion.setLote(datos.lote() == null || datos.lote().isBlank() ? null : datos.lote().trim());
        vacunacion.setObservaciones(datos.observaciones() == null || datos.observaciones().isBlank() ? null : datos.observaciones().trim());
    }

    private VacunacionResponseDTO convertirARespuesta(Vacunacion vacunacion) {
        return new VacunacionResponseDTO(vacunacion.getIdVacunacion(),
                vacunacion.getMascota().getIdMascota(),
                vacunacion.getVacuna().getIdVacuna(),
                vacunacion.getFechaAplicacion(),
                vacunacion.getProximaDosis(),
                vacunacion.getLote(),
                vacunacion.getObservaciones(),
                vacunacion.getMascota().getNombre(),
                vacunacion.getVacuna().getNombre(),
                vacunacion.getVeterinario().getNombre() + " " + vacunacion.getVeterinario().getApellido());
    }

}
