package com.veterinary.pet.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import com.veterinary.pet.entity.DetalleVenta;

public interface DetalleVentaRepository extends JpaRepository<DetalleVenta, Long> {
    java.util.List<DetalleVenta> findAllByVenta_IdVentaOrderByProducto_IdProductoAsc(Long idVenta);
}
