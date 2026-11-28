package com.veterinary.pet.service;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.NoSuchElementException;

import org.springframework.stereotype.Service;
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
            throw new IllegalArgumentException("Agrega al menos un producto a la venta");
        }
        Venta venta = new Venta();
        venta.setUsuario(usuarioRepository.findByCorreo(correoUsuario)
                .orElseThrow(() -> new IllegalArgumentException("Usuario autenticado no encontrado")));
        venta.setPropietario(buscarPropietario(datos.getIdPropietario()));
        venta.setFechaVenta(LocalDateTime.now());
        venta.setEstado(EstadoVenta.REGISTRADA);
        venta.setStockDescontado(true);

        List<DetalleVenta> detalles = new ArrayList<>();
        BigDecimal total = BigDecimal.ZERO;
        for (DetalleVentaRequestDTO linea : datos.getDetalles()) {
            if (linea == null || linea.idProducto() == null || linea.cantidad() == null || linea.cantidad() <= 0) {
                throw new IllegalArgumentException("Selecciona un producto y una cantidad mayor que cero");
            }
            int cantidad = linea.cantidad();
            if (productoRepository.cambiarStock(linea.idProducto(), -cantidad) == 0) {
                throw new IllegalArgumentException("Producto no disponible o con stock insuficiente");
            }
            Producto producto = productoRepository.findById(linea.idProducto()).orElseThrow();

            DetalleVenta detalle = new DetalleVenta();
            detalle.setVenta(venta);
            detalle.setProducto(producto);
            detalle.setCantidad(cantidad);
            detalle.setPrecioUnitario(producto.getPrecio());
            detalles.add(detalle);
            total = total.add(producto.getPrecio().multiply(BigDecimal.valueOf(cantidad)));
        }

        venta.setTotal(total);
        ventaRepository.save(venta);
        detalleVentaRepository.saveAll(detalles);
        return convertirARespuesta(venta, detalles);
    }

    @Transactional
    public VentaResponseDTO actualizarVenta(Long id, VentaRequestDTO datos) {
        Venta venta = buscarVenta(id);
        if (datos.getEstado() == EstadoVenta.ANULADA) {
            if (ventaRepository.anular(id, EstadoVenta.ANULADA) > 0 && venta.isStockDescontado()) {
                for (DetalleVenta detalle : buscarDetalles(venta)) {
                    productoRepository.cambiarStock(detalle.getProducto().getIdProducto(), detalle.getCantidad());
                }
            }
        } else {
            if (datos.getDetalles() != null && !datos.getDetalles().isEmpty()) {
                throw new IllegalArgumentException("El detalle de una venta registrada se conserva");
            }
            Propietario propietario = buscarPropietario(datos.getIdPropietario());
            if (ventaRepository.cambiarPropietario(id, propietario, EstadoVenta.ANULADA) == 0) {
                throw new IllegalArgumentException("Una venta anulada no se puede modificar");
            }
        }
        Venta actualizada = buscarVenta(id);
        VentaResponseDTO respuesta = convertirARespuesta(actualizada, buscarDetalles(actualizada));
        if (datos.getEstado() == EstadoVenta.ANULADA) {
            respuesta.setEstado(EstadoVenta.ANULADA);
        }
        return respuesta;
    }

    private Venta buscarVenta(Long id) {
        return ventaRepository.findById(id).orElseThrow(() -> new NoSuchElementException("Venta no encontrada"));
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
