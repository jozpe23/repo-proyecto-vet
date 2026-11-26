package com.veterinary.pet.service;

import java.util.List;
import java.util.NoSuchElementException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import com.veterinary.pet.dto.AtencionRequestDTO;
import com.veterinary.pet.dto.AtencionResponseDTO;
import com.veterinary.pet.entity.*;
import com.veterinary.pet.repository.*;

@Service
public class AtencionService {
    private final AtencionRepository atencionRepository;
    private final MascotaRepository mascotaRepository;
    private final CitaRepository citaRepository;
    private final UsuarioRepository usuarioRepository;

    public AtencionService(AtencionRepository atencionRepository,
            MascotaRepository mascotaRepository,
            CitaRepository citaRepository,
            UsuarioRepository usuarioRepository) {
        this.atencionRepository = atencionRepository;
        this.mascotaRepository = mascotaRepository;
        this.citaRepository = citaRepository;
        this.usuarioRepository = usuarioRepository;
    }

    public List<AtencionResponseDTO> listar() {
        return atencionRepository.findAllByOrderByFechaAtencionDesc().stream().map(this::convertirARespuesta).toList();
    }

    @Transactional
    public AtencionResponseDTO registrar(AtencionRequestDTO datos, String correo) {
        Atencion atencion = new Atencion();
        asignarDatos(atencion, datos);
        atencion.setFechaAtencion(java.time.LocalDateTime.now());
        Usuario veterinario = usuarioRepository.findByCorreo(correo)
                .orElseThrow(() -> new IllegalArgumentException("Veterinario no disponible"));
        if (datos.idCita() != null) {
            Cita cita = citaRepository.buscarParaAtender(datos.idCita())
                    .orElseThrow(() -> new IllegalArgumentException("Cita no disponible"));
            if (!cita.getMascota().getIdMascota().equals(datos.idMascota())) {
                throw new IllegalArgumentException("La cita pertenece a otra mascota");
            }
            if (atencionRepository.existsByCita_IdCita(datos.idCita()) || cita.getEstado() == EstadoCita.ATENDIDA) {
                throw new IllegalArgumentException("La cita ya fue atendida");
            }
            if (cita.getEstado() == EstadoCita.CANCELADA) {
                throw new IllegalArgumentException("No se puede atender una cita cancelada");
            }
            veterinario = cita.getVeterinario();
            atencion.setCita(cita);
            cita.setEstado(EstadoCita.ATENDIDA);
        }
        atencion.setVeterinario(veterinario);
        return convertirARespuesta(atencionRepository.save(atencion));
    }

    private void asignarDatos(Atencion atencion, AtencionRequestDTO datos) {
        if (datos.idMascota() == null) {
            throw new IllegalArgumentException("Mascota es obligatorio");
        }
        if (datos.peso() != null && (datos.peso().compareTo(java.math.BigDecimal.valueOf(0.01)) < 0 || datos.peso().compareTo(java.math.BigDecimal.valueOf(9999.99)) > 0 || datos.peso().scale() > 2)) {
            throw new IllegalArgumentException("Peso (kg) está fuera del rango permitido o tiene más de dos decimales");
        }
        if (datos.diagnostico() == null || datos.diagnostico().isBlank()) {
            throw new IllegalArgumentException("Diagnóstico es obligatorio");
        }
        if (datos.diagnostico() != null && datos.diagnostico().trim().length() > 5000) {
            throw new IllegalArgumentException("Diagnóstico supera 5000 caracteres");
        }
        if (datos.tratamiento() != null && datos.tratamiento().trim().length() > 5000) {
            throw new IllegalArgumentException("Tratamiento supera 5000 caracteres");
        }
        if (datos.observaciones() != null && datos.observaciones().trim().length() > 5000) {
            throw new IllegalArgumentException("Observaciones supera 5000 caracteres");
        }
        atencion.setMascota(mascotaRepository.findById(datos.idMascota())
                .orElseThrow(() -> new IllegalArgumentException("Mascota no disponible")));
        atencion.setPeso(datos.peso());
        atencion.setDiagnostico(datos.diagnostico().trim());
        atencion.setTratamiento(datos.tratamiento() == null || datos.tratamiento().isBlank() ? null : datos.tratamiento().trim());
        atencion.setObservaciones(datos.observaciones() == null || datos.observaciones().isBlank() ? null : datos.observaciones().trim());
    }

    private AtencionResponseDTO convertirARespuesta(Atencion atencion) {
        return new AtencionResponseDTO(atencion.getIdAtencion(),
                atencion.getMascota().getIdMascota(),
                atencion.getCita() == null ? null : atencion.getCita().getIdCita(),
                atencion.getPeso(),
                atencion.getDiagnostico(),
                atencion.getTratamiento(),
                atencion.getObservaciones(),
                atencion.getFechaAtencion(),
                atencion.getMascota().getNombre(),
                atencion.getVeterinario().getNombre() + " " + atencion.getVeterinario().getApellido());
    }

}
