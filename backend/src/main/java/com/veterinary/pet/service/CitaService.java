package com.veterinary.pet.service;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.transaction.annotation.Transactional;

import com.veterinary.pet.dto.CatalogoDTO;
import com.veterinary.pet.dto.CitaCatalogosDTO;
import com.veterinary.pet.dto.CitaRequestDTO;
import com.veterinary.pet.dto.CitaResponseDTO;
import com.veterinary.pet.entity.Cita;
import com.veterinary.pet.entity.EstadoCita;
import com.veterinary.pet.entity.EstadoMascota;
import com.veterinary.pet.entity.EstadoUsuario;
import com.veterinary.pet.entity.Mascota;
import com.veterinary.pet.entity.Servicio;
import com.veterinary.pet.entity.Usuario;
import com.veterinary.pet.repository.CitaRepository;
import com.veterinary.pet.repository.MascotaRepository;
import com.veterinary.pet.repository.ServicioRepository;
import com.veterinary.pet.repository.UsuarioRepository;

@Service
public class CitaService {

    private final CitaRepository citaRepository;
    private final MascotaRepository mascotaRepository;
    private final ServicioRepository servicioRepository;
    private final UsuarioRepository usuarioRepository;

    public CitaService(CitaRepository citaRepository, MascotaRepository mascotaRepository,
            ServicioRepository servicioRepository, UsuarioRepository usuarioRepository) {
        this.citaRepository = citaRepository;
        this.mascotaRepository = mascotaRepository;
        this.servicioRepository = servicioRepository;
        this.usuarioRepository = usuarioRepository;
    }

    public List<CitaResponseDTO> listarCitas() {
        return citaRepository.findAllByOrderByFechaHoraAsc().stream()
                .map(this::convertirARespuesta)
                .toList();
    }

    public CitaResponseDTO registrarCita(CitaRequestDTO datos, String correoUsuario) {
        validarDatos(datos);

        Cita cita = new Cita();
        asignarDatos(cita, datos);
        cita.setEstado(datos.getEstado() == null ? EstadoCita.PENDIENTE : datos.getEstado());
        cita.setUsuarioRegistro(buscarUsuarioPorCorreo(correoUsuario));

        return convertirARespuesta(citaRepository.save(cita));
    }

    @Transactional
    public CitaResponseDTO actualizarCita(Long id, CitaRequestDTO datos) {
        validarDatos(datos);

        Cita cita = citaRepository.findByIdCita(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Cita no encontrada"));
        if (cita.getEstado() == EstadoCita.ATENDIDA) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Una cita atendida conserva sus datos históricos");
        }
        asignarDatos(cita, datos);
        cita.setEstado(datos.getEstado() == null ? EstadoCita.PENDIENTE : datos.getEstado());
        return convertirARespuesta(citaRepository.save(cita));
    }

    public void eliminarCita(Long id) {
        citaRepository.delete(buscarCita(id));
    }

    private Cita buscarCita(Long id) {
        return citaRepository.findById(id).orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Cita no encontrada"));
    }

    public CitaCatalogosDTO obtenerCatalogos() {
        List<CatalogoDTO> mascotas = mascotaRepository.findAll().stream()
                .filter(m -> m.getEstado() == EstadoMascota.ACTIVO)
                .map(m -> new CatalogoDTO(
                        m.getIdMascota(),
                        m.getNombre() + " - " + m.getPropietario().getNombre()
                                + " " + m.getPropietario().getApellido()))
                .toList();

        List<CatalogoDTO> servicios = servicioRepository.findAll().stream()
                .filter(Servicio::isActivo)
                .map(s -> new CatalogoDTO(s.getIdServicio(), s.getNombre()))
                .toList();

        List<CatalogoDTO> veterinarios = usuarioRepository.findAll().stream()
                .filter(u -> u.getEstado() == EstadoUsuario.ACTIVO
                        && u.getRol() != null && "ADMIN".equals(u.getRol().getNombre()))
                .map(u -> new CatalogoDTO(
                        u.getIdUsuario(),
                        u.getNombre() + " " + u.getApellido()))
                .toList();

        return new CitaCatalogosDTO(mascotas, servicios, veterinarios);
    }

    private void asignarDatos(Cita cita, CitaRequestDTO datos) {
        Mascota mascota = mascotaRepository.findById(datos.getIdMascota())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.BAD_REQUEST, "La mascota no existe"));

        Servicio servicio = servicioRepository.findById(datos.getIdServicio())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.BAD_REQUEST, "El servicio no existe"));

        Usuario veterinario = usuarioRepository.findById(datos.getIdVeterinario())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.BAD_REQUEST, "El veterinario no existe"));

        if (veterinario.getRol() == null || !"ADMIN".equals(veterinario.getRol().getNombre())) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "El usuario seleccionado no es veterinario");
        }

        cita.setMascota(mascota);
        cita.setServicio(servicio);
        cita.setVeterinario(veterinario);
        cita.setFechaHora(datos.getFechaHora());
        cita.setMotivo(datos.getMotivo().trim());
        cita.setObservaciones(datos.getObservaciones());
    }

    private void validarDatos(CitaRequestDTO datos) {
        if (datos.getEstado() == EstadoCita.ATENDIDA) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Registra una atención para cerrar la cita");
        }
        if (datos.getIdMascota() == null || datos.getIdServicio() == null
                || datos.getIdVeterinario() == null || datos.getFechaHora() == null
                || datos.getMotivo() == null || datos.getMotivo().isBlank()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Completa la mascota, servicio, veterinario, fecha y motivo");
        }
    }

    private Usuario buscarUsuarioPorCorreo(String correo) {
        return usuarioRepository.findByCorreo(correo)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.BAD_REQUEST, "Usuario autenticado no encontrado"));
    }

    private CitaResponseDTO convertirARespuesta(Cita cita) {
        String mascota = cita.getMascota().getNombre() + " - "
                + cita.getMascota().getPropietario().getNombre() + " "
                + cita.getMascota().getPropietario().getApellido();

        String veterinario = cita.getVeterinario().getNombre() + " "
                + cita.getVeterinario().getApellido();

        return new CitaResponseDTO(
                cita.getIdCita(),
                cita.getMascota().getIdMascota(),
                mascota,
                cita.getServicio().getIdServicio(),
                cita.getServicio().getNombre(),
                cita.getVeterinario().getIdUsuario(),
                veterinario,
                cita.getUsuarioRegistro().getCorreo(),
                cita.getFechaHora(),
                cita.getMotivo(),
                cita.getEstado(),
                cita.getObservaciones());
    }
}
