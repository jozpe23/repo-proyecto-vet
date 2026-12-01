package com.veterinary.pet.service;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.transaction.annotation.Transactional;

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

    @Transactional
    public VentaResponseDTO registrarVenta(VentaRequestDTO datos, String correoUsuario) {
        if (datos.getDetalles() == null || datos.getDetalles().isEmpty()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Agrega al menos un producto a la venta");
        }
        Venta venta = new Venta();
        venta.setUsuario(usuarioRepository.findByCorreo(correoUsuario)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.BAD_REQUEST, "Usuario autenticado no encontrado")));
        venta.setPropietario(buscarPropietario(datos.getIdPropietario()));
        venta.setFechaVenta(LocalDateTime.now());
        venta.setEstado(EstadoVenta.REGISTRADA);
        venta.setStockDescontado(true);

        List<DetalleVenta> detalles = new ArrayList<>();
        BigDecimal total = BigDecimal.ZERO;
        for (DetalleVentaRequestDTO linea : datos.getDetalles()) {
            DetalleVenta detalle = crearDetalle(venta, linea);
            detalles.add(detalle);
            total = total.add(detalle.getPrecioUnitario().multiply(BigDecimal.valueOf(detalle.getCantidad())));
        }

        venta.setTotal(total);
        ventaRepository.save(venta);
        detalleVentaRepository.saveAll(detalles);
        return convertirARespuesta(venta, detalles);
    }

    private DetalleVenta crearDetalle(Venta venta, DetalleVentaRequestDTO linea) {
        if (linea == null || linea.idProducto() == null || linea.cantidad() == null || linea.cantidad() <= 0) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Selecciona un producto y una cantidad válida");
        }
        Producto producto = buscarProducto(linea.idProducto());
        int cantidad = linea.cantidad();
        if (!Boolean.TRUE.equals(producto.getActivo()) || producto.getStock() < cantidad) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Producto no disponible o con stock insuficiente");
        }
        producto.setStock(producto.getStock() - cantidad);
        productoRepository.save(producto);

        DetalleVenta detalle = new DetalleVenta();
        detalle.setVenta(venta);
        detalle.setProducto(producto);
        detalle.setCantidad(cantidad);
        detalle.setPrecioUnitario(producto.getPrecio());
        return detalle;
    }

    @Transactional
    public VentaResponseDTO actualizarVenta(Long id, VentaRequestDTO datos) {
        Venta venta = ventaRepository.findByIdVenta(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Venta no encontrada"));
        if (datos.getEstado() == EstadoVenta.ANULADA) {
            if (venta.getEstado() != EstadoVenta.ANULADA && venta.isStockDescontado()) {
                for (DetalleVentaRequestDTO detalle : detalleVentaRepository.listarCantidades(id)) {
                    Producto producto = buscarProducto(detalle.idProducto());
                    producto.setStock(Math.addExact(producto.getStock(), detalle.cantidad()));
                    productoRepository.save(producto);
                }
            }
            venta.setEstado(EstadoVenta.ANULADA);
            venta.setStockDescontado(false);
        } else {
            if (venta.getEstado() == EstadoVenta.ANULADA) {
                throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Una venta anulada no se puede modificar");
            }
            if (datos.getDetalles() != null && !datos.getDetalles().isEmpty()) {
                throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "El detalle de la venta no se puede editar");
            }
            venta.setPropietario(buscarPropietario(datos.getIdPropietario()));
        }

        return convertirARespuesta(ventaRepository.save(venta), buscarDetalles(venta));
    }

    private Producto buscarProducto(Long id) {
        return productoRepository.findByIdProducto(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.BAD_REQUEST, "Producto no disponible"));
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
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.BAD_REQUEST, "El propietario no existe"));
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
