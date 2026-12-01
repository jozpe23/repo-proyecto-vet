package com.veterinary.pet.service;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;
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
        atencion.setFechaAtencion(LocalDateTime.now());
        Usuario veterinario = usuarioRepository.findByCorreo(correo)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.BAD_REQUEST, "Veterinario no disponible"));
        if (datos.idCita() != null) {
            Cita cita = citaRepository.findByIdCita(datos.idCita())
                    .orElseThrow(() -> new ResponseStatusException(HttpStatus.BAD_REQUEST, "Cita no disponible"));
            if (cita.getEstado() == EstadoCita.ATENDIDA || cita.getEstado() == EstadoCita.CANCELADA
                    || !cita.getMascota().getIdMascota().equals(datos.idMascota())) {
                throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "La cita no está disponible para esta mascota");
            }
            cita.setEstado(EstadoCita.ATENDIDA);
            citaRepository.save(cita);
            veterinario = cita.getVeterinario();
            atencion.setCita(cita);
        }
        atencion.setVeterinario(veterinario);
        return convertirARespuesta(atencionRepository.save(atencion));
    }

    private void asignarDatos(Atencion atencion, AtencionRequestDTO datos) {
        if (datos.idMascota() == null || datos.diagnostico() == null || datos.diagnostico().isBlank()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Selecciona la mascota e ingresa el diagnóstico");
        }
        BigDecimal peso = datos.peso();
        if (peso != null && peso.signum() <= 0) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "El peso debe ser mayor que cero");
        }
        atencion.setMascota(mascotaRepository.findById(datos.idMascota())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.BAD_REQUEST, "Mascota no disponible")));
        atencion.setPeso(peso);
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
