package com.veterinary.pet.service;

import java.nio.charset.StandardCharsets;
import java.time.LocalDate;
import java.util.List;

import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import com.veterinary.pet.dto.RolResponseDTO;
import com.veterinary.pet.dto.UsuarioRequestDTO;
import com.veterinary.pet.dto.UsuarioResponseDTO;
import com.veterinary.pet.entity.EstadoUsuario;
import com.veterinary.pet.entity.Rol;
import com.veterinary.pet.entity.Usuario;
import com.veterinary.pet.repository.RolRepository;
import com.veterinary.pet.repository.UsuarioRepository;

@Service
public class UsuarioService {

    private final UsuarioRepository usuarioRepository;
    private final RolRepository rolRepository;
    private final PasswordEncoder passwordEncoder;

    public UsuarioService(UsuarioRepository usuarioRepository,
                          RolRepository rolRepository,
                          PasswordEncoder passwordEncoder) {
        this.usuarioRepository = usuarioRepository;
        this.rolRepository = rolRepository;
        this.passwordEncoder = passwordEncoder;
    }

    public List<UsuarioResponseDTO> listarUsuarios() {
        return usuarioRepository.listarConRol().stream()
                .map(this::mapearADTO)
                .toList();
    }

    public UsuarioResponseDTO obtenerPorId(Long id) {
        Usuario usuario = buscarUsuario(id);
        return mapearADTO(usuario);
    }

    public UsuarioResponseDTO registrarUsuario(UsuarioRequestDTO datos) {
        validarCamposObligatorios(datos, true);

        String correoLimpio = datos.getCorreo().trim();

        Rol rol = rolRepository.findById(datos.getIdRol())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.BAD_REQUEST, "El rol seleccionado no existe"));

        EstadoUsuario estado = datos.getEstado() != null ? datos.getEstado() : EstadoUsuario.ACTIVO;

        String passwordEncriptada = passwordEncoder.encode(datos.getPassword());

        Usuario nuevoUsuario = new Usuario(
                datos.getNombre().trim(),
                datos.getApellido().trim(),
                correoLimpio,
                passwordEncriptada,
                estado,
                LocalDate.now(),
                rol
        );

        Usuario usuarioGuardado = usuarioRepository.save(nuevoUsuario);
        return mapearADTO(usuarioGuardado);
    }

    public UsuarioResponseDTO actualizarUsuario(Long id, UsuarioRequestDTO datos) {
        Usuario usuario = buscarUsuario(id);

        validarCamposObligatorios(datos, false);

        String nuevoCorreo = datos.getCorreo().trim();

        usuario.setNombre(datos.getNombre().trim());
        usuario.setApellido(datos.getApellido().trim());
        usuario.setCorreo(nuevoCorreo);

        Rol rol = rolRepository.findById(datos.getIdRol())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.BAD_REQUEST, "El rol seleccionado no existe"));
        usuario.setRol(rol);

        if (datos.getEstado() != null) {
            usuario.setEstado(datos.getEstado());
        }

        if (datos.getPassword() != null && !datos.getPassword().isBlank()) {
            usuario.setPassword(passwordEncoder.encode(datos.getPassword()));
        }

        Usuario usuarioActualizado = usuarioRepository.save(usuario);
        return mapearADTO(usuarioActualizado);
    }

    public void eliminarUsuario(Long id) {
        Usuario usuario = buscarUsuario(id);

        usuarioRepository.delete(usuario);
    }

    public List<RolResponseDTO> listarRoles() {
        return rolRepository.findAll().stream()
                .map(r -> new RolResponseDTO(r.getIdRol(), r.getNombre(), r.getDescripcion()))
                .toList();
    }

    private Usuario buscarUsuario(Long id) {
        return usuarioRepository.findById(id).orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Usuario no encontrado"));
    }

    private void validarCamposObligatorios(UsuarioRequestDTO datos, boolean requiereClave) {
        if (datos.getNombre() == null || datos.getNombre().isBlank()
                || datos.getApellido() == null || datos.getApellido().isBlank()
                || datos.getCorreo() == null || datos.getCorreo().isBlank() || datos.getIdRol() == null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Ingresa el nombre, apellido, correo y rol");
        }
        String clave = datos.getPassword();
        if ((requiereClave && (clave == null || clave.isBlank()))
                || (clave != null && clave.getBytes(StandardCharsets.UTF_8).length > 72)) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Ingresa una contraseña válida");
        }
    }

    private UsuarioResponseDTO mapearADTO(Usuario u) {
        return new UsuarioResponseDTO(
                u.getIdUsuario(),
                u.getNombre(),
                u.getApellido(),
                u.getCorreo(),
                u.getEstado(),
                u.getFechaCreacion(),
                u.getRol() != null ? u.getRol().getIdRol() : null,
                u.getRol() != null ? u.getRol().getNombre() : null,
                u.getRol() != null ? u.getRol().getDescripcion() : null
        );
    }
}
