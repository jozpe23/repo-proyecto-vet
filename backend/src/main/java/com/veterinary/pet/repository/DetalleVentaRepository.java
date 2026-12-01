package com.veterinary.pet.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import com.veterinary.pet.dto.DetalleVentaRequestDTO;
import com.veterinary.pet.entity.DetalleVenta;

public interface DetalleVentaRepository extends JpaRepository<DetalleVenta, Long> {
    List<DetalleVenta> findAllByVenta_IdVentaOrderByProducto_IdProductoAsc(Long idVenta);

    @Query("""
            SELECT new com.veterinary.pet.dto.DetalleVentaRequestDTO(d.producto.idProducto, d.cantidad)
            FROM DetalleVenta d WHERE d.venta.idVenta = :idVenta ORDER BY d.producto.idProducto
            """)
    List<DetalleVentaRequestDTO> listarCantidades(Long idVenta);
}
