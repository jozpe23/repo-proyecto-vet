package com.veterinary.pet.service;
import com.veterinary.pet.dto.ServicioDTO;
import com.veterinary.pet.entity.Servicio;
import com.veterinary.pet.repository.ServicioRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import java.math.BigDecimal;
import java.util.List;
import java.util.NoSuchElementException;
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
        Servicio servicio = convertirAEntidad(dto);
        servicio = servicioRepository.save(servicio);
        return convertirADto(servicio);
    }

    public ServicioDTO actualizarServicio(Long id, ServicioDTO dto) {
        validar(dto);
        Servicio servicio = buscar(id);
        
        servicio.setNombre(dto.getNombre().trim());
        servicio.setDescripcion(dto.getDescripcion());
        servicio.setPrecio(dto.getPrecio().doubleValue());
        servicio.setDuracion(dto.getDuracion());
        if (dto.getActivo() != null) {
            servicio.setActivo(dto.getActivo());
        }

        servicioRepository.save(servicio);
        return convertirADto(servicio);
    }

    public void eliminarServicio(Long id) {
        servicioRepository.delete(buscar(id));
    }

    private Servicio buscar(Long id) {
        return servicioRepository.findById(id)
                .orElseThrow(() -> new NoSuchElementException("Servicio no encontrado"));
    }

    private void validar(ServicioDTO datos) {
        if (datos.getNombre() == null || datos.getNombre().trim().length() < 2 || datos.getNombre().trim().length() > 255) {
            throw new IllegalArgumentException("El nombre debe tener entre 2 y 255 caracteres");
        }
        if (datos.getDescripcion() == null || datos.getDescripcion().isBlank() || datos.getDescripcion().length() > 255) {
            throw new IllegalArgumentException("La descripción es obligatoria y admite hasta 255 caracteres");
        }
        if (datos.getPrecio() == null || datos.getPrecio().signum() < 0 || datos.getPrecio().scale() > 2
                || datos.getPrecio().compareTo(new BigDecimal("99999999.99")) > 0) {
            throw new IllegalArgumentException("Ingresa un precio válido con hasta dos decimales");
        }
        if (datos.getDuracion() == null || datos.getDuracion() < 1) {
            throw new IllegalArgumentException("La duración debe ser de al menos 1 minuto");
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

    private Servicio convertirAEntidad(ServicioDTO dto) {
        Servicio servicio = new Servicio();
        servicio.setNombre(dto.getNombre().trim());
        servicio.setDescripcion(dto.getDescripcion());
        servicio.setPrecio(dto.getPrecio().doubleValue());
        servicio.setDuracion(dto.getDuracion());
        servicio.setActivo(!Boolean.FALSE.equals(dto.getActivo()));
        return servicio;
    }
}
