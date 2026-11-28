package com.veterinary.pet.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import com.veterinary.pet.entity.Producto;

public interface ProductoRepository extends JpaRepository<Producto, Long> {
    @Modifying
    @Query("""
            UPDATE Producto p SET p.stock = p.stock + :cantidad
            WHERE p.idProducto = :id AND (:cantidad > 0 OR (p.activo = true AND p.stock + :cantidad >= 0))
            """)
    int cambiarStock(Long id, int cantidad);
}
