package com.veterinary.pet.service;

import java.time.LocalDate;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;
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
        return vacunacionRepository.findAllByOrderByFechaAplicacionDesc().stream().map(this::convertirARespuesta)
                .toList();
    }

    public VacunacionResponseDTO registrar(VacunacionRequestDTO datos, String correo) {
        if (datos.idMascota() == null || datos.idVacuna() == null || datos.fechaAplicacion() == null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                    "Selecciona la mascota, la vacuna y la fecha de aplicación");
        }
        if (datos.fechaAplicacion().isAfter(LocalDate.now())
                || datos.proximaDosis() != null && datos.proximaDosis().isBefore(datos.fechaAplicacion())) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                    "Revisa la fecha de aplicación y la próxima dosis");
        }
        Vacunacion vacunacion = new Vacunacion();
        vacunacion.setMascota(mascotaRepository.findById(datos.idMascota())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.BAD_REQUEST, "Mascota no disponible")));
        vacunacion.setVacuna(vacunaRepository.findById(datos.idVacuna())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.BAD_REQUEST, "Vacuna no disponible")));
        vacunacion.setFechaAplicacion(datos.fechaAplicacion());
        vacunacion.setProximaDosis(datos.proximaDosis());
        vacunacion.setLote(datos.lote() == null || datos.lote().isBlank() ? null : datos.lote().trim());
        vacunacion.setObservaciones(
                datos.observaciones() == null || datos.observaciones().isBlank() ? null : datos.observaciones().trim());
        vacunacion.setVeterinario(usuarioRepository.findByCorreo(correo)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.BAD_REQUEST, "Veterinario no disponible")));
        return convertirARespuesta(vacunacionRepository.save(vacunacion));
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
