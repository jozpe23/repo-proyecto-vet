package com.veterinary.pet.service;

import java.math.BigDecimal;
import java.util.List;
import java.util.NoSuchElementException;
import org.springframework.stereotype.Service;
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

    public ProductoResponseDTO registrar(ProductoRequestDTO datos) {
        Producto producto = new Producto();
        asignarDatos(producto, datos);
        return convertirARespuesta(productoRepository.save(producto));
    }

    public ProductoResponseDTO actualizar(Long id, ProductoRequestDTO datos) {
        Producto producto = buscar(id);
        asignarDatos(producto, datos);
        return convertirARespuesta(productoRepository.save(producto));
    }

    public void eliminar(Long id) {
        productoRepository.delete(buscar(id));
    }

    private Producto buscar(Long id) {
        return productoRepository.findById(id).orElseThrow(() -> new NoSuchElementException("Registro no encontrado"));
    }

    private void asignarDatos(Producto producto, ProductoRequestDTO datos) {
        if (datos.codigo() == null || datos.codigo().isBlank()
                || datos.nombre() == null || datos.nombre().isBlank()) {
            throw new IllegalArgumentException("Ingresa el código y el nombre");
        }
        BigDecimal precio = datos.precio();
        if (precio == null || precio.signum() < 0) {
            throw new IllegalArgumentException("Ingresa un precio igual o mayor que cero");
        }
        if (datos.stock() == null || datos.stock() < 0) {
            throw new IllegalArgumentException("El stock debe ser cero o mayor");
        }
        if (datos.activo() == null) {
            throw new IllegalArgumentException("Estado es obligatorio");
        }
        producto.setCodigo(datos.codigo().trim());
        producto.setNombre(datos.nombre().trim());
        producto.setDescripcion(
                datos.descripcion() == null || datos.descripcion().isBlank() ? null : datos.descripcion().trim());
        producto.setCategoria(
                datos.categoria() == null || datos.categoria().isBlank() ? null : datos.categoria().trim());
        producto.setPrecio(precio);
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
