package com.veterinary.pet.service;

import java.util.List;
import java.util.NoSuchElementException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import com.veterinary.pet.dto.ProductoRequestDTO;
import com.veterinary.pet.dto.ProductoResponseDTO;
import com.veterinary.pet.entity.*;
import com.veterinary.pet.repository.*;

@Service
public class ProductoService {
    private final ProductoRepository productoRepository;

    public ProductoService(ProductoRepository productoRepository) {
        this.productoRepository = productoRepository;
    }

    public List<ProductoResponseDTO> listar() {
        return productoRepository.findAll().stream().map(this::convertirARespuesta).toList();
    }

    @Transactional
    public ProductoResponseDTO registrar(ProductoRequestDTO datos) {
        Producto producto = new Producto();
        asignarDatos(producto, datos);
        return convertirARespuesta(productoRepository.save(producto));
    }

    @Transactional
    public ProductoResponseDTO actualizar(Long id, ProductoRequestDTO datos) {
        Producto producto = buscar(id);
        asignarDatos(producto, datos);
        return convertirARespuesta(productoRepository.save(producto));
    }

    @Transactional
    public void eliminar(Long id) {
        productoRepository.delete(buscar(id));
    }

    private Producto buscar(Long id) {
        return productoRepository.buscarConBloqueo(id).orElseThrow(() -> new NoSuchElementException("Registro no encontrado"));
    }

    private void asignarDatos(Producto producto, ProductoRequestDTO datos) {
        if (datos.codigo() == null || datos.codigo().isBlank()) {
            throw new IllegalArgumentException("Código es obligatorio");
        }
        if (datos.codigo() != null && datos.codigo().trim().length() > 30) {
            throw new IllegalArgumentException("Código supera 30 caracteres");
        }
        if (datos.nombre() == null || datos.nombre().isBlank()) {
            throw new IllegalArgumentException("Nombre es obligatorio");
        }
        if (datos.nombre() != null && datos.nombre().trim().length() > 120) {
            throw new IllegalArgumentException("Nombre supera 120 caracteres");
        }
        if (datos.descripcion() != null && datos.descripcion().trim().length() > 300) {
            throw new IllegalArgumentException("Descripción supera 300 caracteres");
        }
        if (datos.categoria() != null && datos.categoria().trim().length() > 80) {
            throw new IllegalArgumentException("Categoría supera 80 caracteres");
        }
        if (datos.precio() == null) {
            throw new IllegalArgumentException("Precio (S/) es obligatorio");
        }
        if (datos.precio() != null && (datos.precio().compareTo(java.math.BigDecimal.valueOf(0)) < 0 || datos.precio().compareTo(java.math.BigDecimal.valueOf(99999999.99)) > 0 || datos.precio().scale() > 2)) {
            throw new IllegalArgumentException("Precio (S/) está fuera del rango permitido o tiene más de dos decimales");
        }
        if (datos.stock() == null) {
            throw new IllegalArgumentException("Stock es obligatorio");
        }
        if (datos.stock() != null && datos.stock() < 0) {
            throw new IllegalArgumentException("Stock está fuera del rango permitido");
        }
        if (datos.activo() == null) {
            throw new IllegalArgumentException("Estado es obligatorio");
        }
        producto.setCodigo(datos.codigo().trim());
        producto.setNombre(datos.nombre().trim());
        producto.setDescripcion(datos.descripcion() == null || datos.descripcion().isBlank() ? null : datos.descripcion().trim());
        producto.setCategoria(datos.categoria() == null || datos.categoria().isBlank() ? null : datos.categoria().trim());
        producto.setPrecio(datos.precio());
        producto.setStock(datos.stock());
        producto.setActivo(datos.activo());
    }

    private ProductoResponseDTO convertirARespuesta(Producto producto) {
        return new ProductoResponseDTO(producto.getIdProducto(),
                producto.getCodigo(),
                producto.getNombre(),
                producto.getDescripcion(),
                producto.getCategoria(),
                producto.getPrecio(),
                producto.getStock(),
                producto.getActivo());
    }

}
