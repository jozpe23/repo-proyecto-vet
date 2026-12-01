package com.veterinary.pet.controller;
import com.veterinary.pet.dto.ServicioDTO;
import com.veterinary.pet.service.ServicioService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping({"/api/servicios", "/servicios"})
public class ServicioController {

    @Autowired
    private ServicioService servicioService;

    @GetMapping
    public ResponseEntity<List<ServicioDTO>> listarServicios() {
        return ResponseEntity.ok(servicioService.listarTodos());
    }

    @PostMapping
    public ResponseEntity<?> crearServicio(@RequestBody ServicioDTO servicioDTO) {
        try {
            return ResponseEntity.ok(servicioService.crearServicio(servicioDTO));
        } catch (Exception error) {
            return ResponseEntity.badRequest().body(Map.of("error", "No se pudo registrar el servicio"));
        }
    }

    @PutMapping("/{id}")
    public ResponseEntity<?> actualizarServicio(@PathVariable Long id, @RequestBody ServicioDTO servicioDTO) {
        try {
            return ResponseEntity.ok(servicioService.actualizarServicio(id, servicioDTO));
        } catch (Exception error) {
            return ResponseEntity.badRequest().body(Map.of("error", "No se pudo actualizar el servicio"));
        }
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<?> eliminarServicio(@PathVariable Long id) {
        try {
            servicioService.eliminarServicio(id);
            return ResponseEntity.noContent().build();
        } catch (Exception error) {
            return ResponseEntity.badRequest().body(Map.of("error", "No se pudo eliminar el servicio"));
        }
    }
}
