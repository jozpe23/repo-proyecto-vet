package com.veterinary.pet.service;
import com.veterinary.pet.dto.ServicioDTO;
import com.veterinary.pet.entity.Servicio;
import com.veterinary.pet.repository.ServicioRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;
import java.math.BigDecimal;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class ServicioService {

    @Autowired
    private ServicioRepository servicioRepository;

    public List<ServicioDTO> listarTodos() {
        return servicioRepository.findAll().stream().map(this::convertirADto).collect(Collectors.toList());
    }

    public ServicioDTO crearServicio(ServicioDTO dto) {
        validar(dto);
        Servicio servicio = new Servicio();
        asignarDatos(servicio, dto);
        return convertirADto(servicioRepository.save(servicio));
    }

    public ServicioDTO actualizarServicio(Long id, ServicioDTO dto) {
        validar(dto);
        Servicio servicio = buscar(id);
        asignarDatos(servicio, dto);
        return convertirADto(servicioRepository.save(servicio));
    }

    public void eliminarServicio(Long id) {
        servicioRepository.delete(buscar(id));
    }

    private Servicio buscar(Long id) {
        return servicioRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Servicio no encontrado"));
    }

    private void validar(ServicioDTO datos) {
        if (datos.getNombre() == null || datos.getNombre().isBlank()
                || datos.getDescripcion() == null || datos.getDescripcion().isBlank()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Ingresa el nombre y la descripción");
        }
        if (datos.getPrecio() == null || datos.getPrecio().signum() < 0
                || datos.getDuracion() == null || datos.getDuracion() < 1) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Revisa el precio y la duración");
        }
    }

    private ServicioDTO convertirADto(Servicio servicio) {
        ServicioDTO dto = new ServicioDTO();
        dto.setIdServicio(servicio.getIdServicio());
        dto.setNombre(servicio.getNombre());
        dto.setDescripcion(servicio.getDescripcion());
        Double precio = servicio.getPrecio();
        dto.setPrecio(precio == null ? null : BigDecimal.valueOf(precio));
        dto.setDuracion(servicio.getDuracion());
        dto.setActivo(servicio.isActivo());
        return dto;
    }

    private void asignarDatos(Servicio servicio, ServicioDTO dto) {
        servicio.setNombre(dto.getNombre().trim());
        servicio.setDescripcion(dto.getDescripcion());
        servicio.setPrecio(dto.getPrecio().doubleValue());
        servicio.setDuracion(dto.getDuracion());
        if (dto.getActivo() != null) {
            servicio.setActivo(dto.getActivo());
        }
    }
}
