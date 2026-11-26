package com.veterinary.pet.config;

import java.nio.charset.StandardCharsets;
import java.time.LocalDate;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Profile;
import org.springframework.security.crypto.password.PasswordEncoder;

import com.veterinary.pet.entity.EstadoUsuario;
import com.veterinary.pet.entity.Usuario;
import com.veterinary.pet.repository.RolRepository;
import com.veterinary.pet.repository.UsuarioRepository;

@Configuration
@Profile("prod")
public class AdministradorInicialConfig {

    @Bean
    @ConditionalOnProperty(name = "VET_ADMIN_EMAIL")
    public CommandLineRunner crearAdministrador(UsuarioRepository usuarios, RolRepository roles,
            PasswordEncoder codificador, @Value("${VET_ADMIN_EMAIL}") String correo,
            @Value("${VET_ADMIN_PASSWORD}") String clave) {
        return argumentos -> {
            String correoLimpio = correo.trim();
            if (correoLimpio.length() > 100 || !correoLimpio.matches("[^\\s@]+@[^\\s@]+\\.[^\\s@]+")
                    || clave.isBlank() || clave.length() < 12 || clave.getBytes(StandardCharsets.UTF_8).length > 72) {
                throw new IllegalArgumentException("Revisa el correo y la contraseña del administrador inicial");
            }
            if (usuarios.findByCorreo(correoLimpio).isPresent()) {
                return;
            }
            var rol = roles.findByNombre("ADMIN")
                    .orElseThrow(() -> new IllegalStateException("Carga el rol ADMIN antes de iniciar PetaPet"));
            usuarios.save(new Usuario("Administrador", "PetaPet", correoLimpio,
                    codificador.encode(clave), EstadoUsuario.ACTIVO, LocalDate.now(), rol));
        };
    }
}
