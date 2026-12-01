package com.veterinary.pet.service;

import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;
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

    public PropietarioResponseDTO registrar(PropietarioRequestDTO datos) {
        Propietario propietario = new Propietario();
        asignarDatos(propietario, datos);
        return convertirARespuesta(propietarioRepository.save(propietario));
    }

    public PropietarioResponseDTO actualizar(Long id, PropietarioRequestDTO datos) {
        Propietario propietario = buscar(id);
        asignarDatos(propietario, datos);
        return convertirARespuesta(propietarioRepository.save(propietario));
    }

    public void eliminar(Long id) {
        propietarioRepository.delete(buscar(id));
    }

    private Propietario buscar(Long id) {
        return propietarioRepository.findById(id).orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Registro no encontrado"));
    }

    private void asignarDatos(Propietario propietario, PropietarioRequestDTO datos) {
        if (datos.nombre() == null || datos.nombre().isBlank()
                || datos.apellido() == null || datos.apellido().isBlank()
                || datos.telefono() == null || datos.telefono().isBlank()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Ingresa el nombre, apellido y teléfono");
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
