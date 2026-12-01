package com.veterinary.pet.service;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.NoSuchElementException;

import org.springframework.stereotype.Service;

import com.veterinary.pet.dto.*;
import com.veterinary.pet.entity.*;
import com.veterinary.pet.repository.*;

@Service
public class VentaService {

    private final VentaRepository ventaRepository;
    private final UsuarioRepository usuarioRepository;
    private final PropietarioRepository propietarioRepository;
    private final ProductoRepository productoRepository;
    private final DetalleVentaRepository detalleVentaRepository;

    public VentaService(VentaRepository ventaRepository, UsuarioRepository usuarioRepository,
            PropietarioRepository propietarioRepository, ProductoRepository productoRepository,
            DetalleVentaRepository detalleVentaRepository) {
        this.ventaRepository = ventaRepository;
        this.usuarioRepository = usuarioRepository;
        this.propietarioRepository = propietarioRepository;
        this.productoRepository = productoRepository;
        this.detalleVentaRepository = detalleVentaRepository;
    }

    public List<VentaResponseDTO> listarVentas() {
        return ventaRepository.findAllByOrderByFechaVentaDesc().stream()
                .map(venta -> convertirARespuesta(venta, buscarDetalles(venta)))
                .toList();
    }

    public VentaResponseDTO registrarVenta(VentaRequestDTO datos, String correoUsuario) {
        if (datos.getDetalles() == null || datos.getDetalles().isEmpty()) {
            throw new IllegalArgumentException("Agrega al menos un producto a la venta");
        }
        Venta venta = new Venta();
        venta.setUsuario(usuarioRepository.findByCorreo(correoUsuario)
                .orElseThrow(() -> new IllegalArgumentException("Usuario autenticado no encontrado")));
        venta.setPropietario(buscarPropietario(datos.getIdPropietario()));
        venta.setFechaVenta(LocalDateTime.now());
        venta.setEstado(EstadoVenta.REGISTRADA);

        List<DetalleVenta> detalles = new ArrayList<>();
        BigDecimal total = BigDecimal.ZERO;
        List<Long> productos = new ArrayList<>();
        for (DetalleVentaRequestDTO linea : datos.getDetalles()) {
            DetalleVenta detalle = crearDetalle(venta, linea);
            Long idProducto = detalle.getProducto().getIdProducto();
            if (productos.contains(idProducto)) {
                throw new IllegalArgumentException("Agrega cada producto una sola vez");
            }
            productos.add(idProducto);
            detalles.add(detalle);
            total = total.add(detalle.getPrecioUnitario().multiply(BigDecimal.valueOf(detalle.getCantidad())));
        }

        venta.setTotal(total);
        ventaRepository.save(venta);
        detalleVentaRepository.saveAll(detalles);
        List<Producto> inventario = new ArrayList<>();
        for (DetalleVenta detalle : detalles) {
            Producto producto = detalle.getProducto();
            producto.setStock(producto.getStock() - detalle.getCantidad());
            inventario.add(producto);
        }
        productoRepository.saveAll(inventario);
        venta.setStockDescontado(true);
        return convertirARespuesta(ventaRepository.save(venta), detalles);
    }

    private DetalleVenta crearDetalle(Venta venta, DetalleVentaRequestDTO linea) {
        if (linea == null || linea.idProducto() == null || linea.cantidad() == null || linea.cantidad() <= 0) {
            throw new IllegalArgumentException("Selecciona un producto y una cantidad válida");
        }
        Producto producto = buscarProducto(linea.idProducto());
        int cantidad = linea.cantidad();
        if (!Boolean.TRUE.equals(producto.getActivo()) || producto.getStock() < cantidad) {
            throw new IllegalArgumentException("Producto no disponible o con stock insuficiente");
        }
        DetalleVenta detalle = new DetalleVenta();
        detalle.setVenta(venta);
        detalle.setProducto(producto);
        detalle.setCantidad(cantidad);
        detalle.setPrecioUnitario(producto.getPrecio());
        return detalle;
    }

    public VentaResponseDTO actualizarVenta(Long id, VentaRequestDTO datos) {
        Venta venta = ventaRepository.findById(id)
                .orElseThrow(() -> new NoSuchElementException("Venta no encontrada"));
        if (datos.getEstado() == EstadoVenta.ANULADA) {
            anularVenta(venta);
        } else {
            if (venta.getEstado() == EstadoVenta.ANULADA) {
                throw new IllegalArgumentException("Una venta anulada no se puede modificar");
            }
            if (datos.getDetalles() != null && !datos.getDetalles().isEmpty()) {
                throw new IllegalArgumentException("El detalle de la venta no se puede editar");
            }
            venta.setPropietario(buscarPropietario(datos.getIdPropietario()));
        }

        return convertirARespuesta(ventaRepository.save(venta), buscarDetalles(venta));
    }

    private void anularVenta(Venta venta) {
        if (venta.getEstado() == EstadoVenta.ANULADA) {
            return;
        }
        if (venta.isStockDescontado()) {
            List<Producto> inventario = new ArrayList<>();
            for (DetalleVenta detalle : buscarDetalles(venta)) {
                Producto producto = detalle.getProducto();
                producto.setStock(producto.getStock() + detalle.getCantidad());
                inventario.add(producto);
            }
            productoRepository.saveAll(inventario);
        }
        venta.setEstado(EstadoVenta.ANULADA);
        venta.setStockDescontado(false);
    }

    private Producto buscarProducto(Long id) {
        return productoRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Producto no disponible"));
    }

    public VentaCatalogosDTO obtenerCatalogos() {
        List<CatalogoDTO> propietarios = propietarioRepository.findAll().stream()
                .map(p -> new CatalogoDTO(p.getIdPropietario(), p.getNombre() + " " + p.getApellido()))
                .toList();
        List<ProductoVentaDTO> productos = productoRepository.findAll().stream()
                .filter(p -> Boolean.TRUE.equals(p.getActivo()) && p.getStock() > 0)
                .map(p -> new ProductoVentaDTO(p.getIdProducto(), p.getNombre(), p.getPrecio(), p.getStock()))
                .toList();
        return new VentaCatalogosDTO(propietarios, productos);
    }

    private Propietario buscarPropietario(Long id) {
        if (id == null) {
            return null;
        }
        return propietarioRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("El propietario no existe"));
    }

    private List<DetalleVenta> buscarDetalles(Venta venta) {
        return detalleVentaRepository.findAllByVenta_IdVentaOrderByProducto_IdProductoAsc(venta.getIdVenta());
    }

    private VentaResponseDTO convertirARespuesta(Venta venta, List<DetalleVenta> detalles) {
        Propietario propietario = venta.getPropietario();
        VentaResponseDTO respuesta = new VentaResponseDTO(
                venta.getIdVenta(), venta.getUsuario().getCorreo(),
                propietario == null ? null : propietario.getIdPropietario(),
                propietario == null ? "Público general" : propietario.getNombre() + " " + propietario.getApellido(),
                venta.getFechaVenta(), venta.getTotal(), venta.getEstado());
        respuesta.setDetalles(detalles.stream()
                .map(d -> new DetalleVentaResponseDTO(d.getProducto().getIdProducto(),
                        d.getProducto().getNombre(), d.getCantidad(), d.getPrecioUnitario()))
                .toList());
        return respuesta;
    }
}
