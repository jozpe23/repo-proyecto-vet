package com.veterinary.pet.service;

import java.util.List;
import java.util.NoSuchElementException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import com.veterinary.pet.dto.PropietarioRequestDTO;
import com.veterinary.pet.dto.PropietarioResponseDTO;
import com.veterinary.pet.entity.*;
import com.veterinary.pet.repository.*;

@Service
public class PropietarioService {
    private final PropietarioRepository propietarioRepository;

    public PropietarioService(PropietarioRepository propietarioRepository) {
        this.propietarioRepository = propietarioRepository;
    }

    public List<PropietarioResponseDTO> listar() {
        return propietarioRepository.findAll().stream().map(this::convertirARespuesta).toList();
    }

    @Transactional
    public PropietarioResponseDTO registrar(PropietarioRequestDTO datos) {
        Propietario propietario = new Propietario();
        asignarDatos(propietario, datos);
        return convertirARespuesta(propietarioRepository.save(propietario));
    }

    @Transactional
    public PropietarioResponseDTO actualizar(Long id, PropietarioRequestDTO datos) {
        Propietario propietario = buscar(id);
        asignarDatos(propietario, datos);
        return convertirARespuesta(propietarioRepository.save(propietario));
    }

    @Transactional
    public void eliminar(Long id) {
        propietarioRepository.delete(buscar(id));
    }

    private Propietario buscar(Long id) {
        return propietarioRepository.findById(id).orElseThrow(() -> new NoSuchElementException("Registro no encontrado"));
    }

    private void asignarDatos(Propietario propietario, PropietarioRequestDTO datos) {
        if (datos.nombre() == null || datos.nombre().isBlank()) {
            throw new IllegalArgumentException("Nombre es obligatorio");
        }
        if (datos.nombre() != null && datos.nombre().trim().length() > 100) {
            throw new IllegalArgumentException("Nombre supera 100 caracteres");
        }
        if (datos.apellido() == null || datos.apellido().isBlank()) {
            throw new IllegalArgumentException("Apellido es obligatorio");
        }
        if (datos.apellido() != null && datos.apellido().trim().length() > 100) {
            throw new IllegalArgumentException("Apellido supera 100 caracteres");
        }
        if (datos.documento() != null && datos.documento().trim().length() > 20) {
            throw new IllegalArgumentException("Documento supera 20 caracteres");
        }
        if (datos.telefono() == null || datos.telefono().isBlank()) {
            throw new IllegalArgumentException("Teléfono es obligatorio");
        }
        if (datos.telefono() != null && datos.telefono().trim().length() > 20) {
            throw new IllegalArgumentException("Teléfono supera 20 caracteres");
        }
        if (datos.correo() != null && datos.correo().trim().length() > 100) {
            throw new IllegalArgumentException("Correo supera 100 caracteres");
        }
        if (datos.correo() != null && !datos.correo().isBlank() && !datos.correo().trim().matches("[^\\s@]+@[^\\s@]+\\.[^\\s@]+")) {
            throw new IllegalArgumentException("Ingresa un correo válido");
        }
        if (datos.direccion() != null && datos.direccion().trim().length() > 200) {
            throw new IllegalArgumentException("Dirección supera 200 caracteres");
        }
        propietario.setNombre(datos.nombre().trim());
        propietario.setApellido(datos.apellido().trim());
        propietario.setDocumento(datos.documento() == null || datos.documento().isBlank() ? null : datos.documento().trim());
        propietario.setTelefono(datos.telefono().trim());
        propietario.setCorreo(datos.correo() == null || datos.correo().isBlank() ? null : datos.correo().trim());
        propietario.setDireccion(datos.direccion() == null || datos.direccion().isBlank() ? null : datos.direccion().trim());
    }

    private PropietarioResponseDTO convertirARespuesta(Propietario propietario) {
        return new PropietarioResponseDTO(propietario.getIdPropietario(),
                propietario.getNombre(),
                propietario.getApellido(),
                propietario.getDocumento(),
                propietario.getTelefono(),
                propietario.getCorreo(),
                propietario.getDireccion());
    }

}
