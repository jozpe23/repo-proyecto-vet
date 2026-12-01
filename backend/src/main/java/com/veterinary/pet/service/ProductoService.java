package com.veterinary.pet.service;

import java.math.BigDecimal;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;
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

    public ProductoResponseDTO registrar(ProductoRequestDTO datos) {
        Producto producto = new Producto();
        asignarDatos(producto, datos);
        return convertirARespuesta(productoRepository.save(producto));
    }

    @Transactional
    public ProductoResponseDTO actualizar(Long id, ProductoRequestDTO datos) {
        Producto producto = productoRepository.findByIdProducto(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Producto no encontrado"));
        asignarDatos(producto, datos);
        return convertirARespuesta(productoRepository.save(producto));
    }

    public void eliminar(Long id) {
        productoRepository.delete(buscar(id));
    }

    private Producto buscar(Long id) {
        return productoRepository.findById(id).orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Registro no encontrado"));
    }

    private void asignarDatos(Producto producto, ProductoRequestDTO datos) {
        if (datos.codigo() == null || datos.codigo().isBlank()
                || datos.nombre() == null || datos.nombre().isBlank() || datos.activo() == null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Completa los datos del producto");
        }
        BigDecimal precio = datos.precio();
        if (precio == null || precio.signum() < 0 || datos.stock() == null || datos.stock() < 0) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "El precio y el stock deben ser cero o mayores");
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
