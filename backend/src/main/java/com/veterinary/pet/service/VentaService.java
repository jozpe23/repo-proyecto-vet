package com.veterinary.pet.service;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;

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

    @Transactional(readOnly = true)
    public List<VentaResponseDTO> listarVentas() {
        return ventaRepository.findAllByOrderByFechaVentaDesc().stream()
                .map(venta -> convertirARespuesta(venta, buscarDetalles(venta)))
                .toList();
    }

    @Transactional
    public VentaResponseDTO registrarVenta(VentaRequestDTO datos, String correoUsuario) {
        if (datos.getEstado() == EstadoVenta.ANULADA) {
            throw new IllegalArgumentException("Una venta nueva debe estar registrada");
        }

        Map<Long, Integer> cantidades = validarDetalles(datos.getDetalles());
        Venta venta = new Venta();
        venta.setUsuario(usuarioRepository.findByCorreo(correoUsuario)
                .orElseThrow(() -> new IllegalArgumentException("Usuario autenticado no encontrado")));
        venta.setPropietario(buscarPropietario(datos.getIdPropietario()));
        venta.setFechaVenta(LocalDateTime.now());
        venta.setEstado(EstadoVenta.REGISTRADA);
        venta.setStockDescontado(true);

        List<DetalleVenta> detalles = new ArrayList<>();
        BigDecimal total = BigDecimal.ZERO;
        for (Map.Entry<Long, Integer> linea : cantidades.entrySet()) {
            Producto producto = buscarProducto(linea.getKey());
            int cantidad = linea.getValue();
            if (!Boolean.TRUE.equals(producto.getActivo()) || producto.getStock() < cantidad) {
                throw new IllegalArgumentException("Producto inactivo o con stock insuficiente: " + producto.getNombre());
            }

            DetalleVenta detalle = new DetalleVenta();
            detalle.setVenta(venta);
            detalle.setProducto(producto);
            detalle.setCantidad(cantidad);
            detalle.setPrecioUnitario(producto.getPrecio());
            detalles.add(detalle);
            total = total.add(producto.getPrecio().multiply(BigDecimal.valueOf(cantidad)));
            producto.setStock(producto.getStock() - cantidad);
        }

        if (total.compareTo(new BigDecimal("9999999999.99")) > 0) {
            throw new IllegalArgumentException("El total supera el importe permitido");
        }

        venta.setTotal(total);
        ventaRepository.save(venta);
        detalleVentaRepository.saveAll(detalles);
        return convertirARespuesta(venta, detalles);
    }

    @Transactional
    public VentaResponseDTO actualizarVenta(Long id, VentaRequestDTO datos) {
        Venta venta = ventaRepository.buscarConBloqueo(id)
                .orElseThrow(() -> new IllegalArgumentException("Venta no encontrada"));
        List<DetalleVenta> detalles = buscarDetalles(venta);

        if (datos.getEstado() == EstadoVenta.ANULADA) {
            anularVenta(venta, detalles);
        } else {
            if (venta.getEstado() == EstadoVenta.ANULADA) {
                throw new IllegalArgumentException("Una venta anulada no se puede modificar");
            }
            if (datos.getDetalles() != null && !datos.getDetalles().isEmpty()) {
                throw new IllegalArgumentException("El detalle de una venta registrada se conserva");
            }
            venta.setPropietario(buscarPropietario(datos.getIdPropietario()));
        }
        return convertirARespuesta(venta, detalles);
    }

    private void anularVenta(Venta venta, List<DetalleVenta> detalles) {
        if (venta.getEstado() == EstadoVenta.ANULADA) {
            return;
        }
        if (venta.isStockDescontado()) {
            for (DetalleVenta detalle : detalles) {
                int filas = productoRepository.reponerStock(detalle.getProducto().getIdProducto(), detalle.getCantidad());
                if (filas != 1) {
                    throw new IllegalArgumentException("La reposición supera el stock permitido");
                }
            }
            venta.setStockDescontado(false);
        }
        venta.setEstado(EstadoVenta.ANULADA);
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

    private Map<Long, Integer> validarDetalles(List<DetalleVentaRequestDTO> detalles) {
        if (detalles == null || detalles.isEmpty()) {
            throw new IllegalArgumentException("Agrega al menos un producto a la venta");
        }
        Map<Long, Integer> cantidades = new TreeMap<>();
        for (DetalleVentaRequestDTO detalle : detalles) {
            if (detalle == null || detalle.idProducto() == null || detalle.idProducto() <= 0
                    || detalle.cantidad() == null || detalle.cantidad() <= 0) {
                throw new IllegalArgumentException("Selecciona un producto y una cantidad mayor que cero");
            }
            if (cantidades.putIfAbsent(detalle.idProducto(), detalle.cantidad()) != null) {
                throw new IllegalArgumentException("Cada producto puede aparecer una sola vez por venta");
            }
        }
        return cantidades;
    }

    private Producto buscarProducto(Long id) {
        return productoRepository.buscarConBloqueo(id)
                .orElseThrow(() -> new IllegalArgumentException("El producto no existe"));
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
