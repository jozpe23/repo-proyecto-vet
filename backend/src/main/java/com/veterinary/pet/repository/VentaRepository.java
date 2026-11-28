package com.veterinary.pet.repository;

import java.math.BigDecimal;
import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.veterinary.pet.entity.EstadoVenta;
import com.veterinary.pet.entity.Venta;

import com.veterinary.pet.entity.Propietario;

public interface VentaRepository extends JpaRepository<Venta, Long> {

    List<Venta> findAllByOrderByFechaVentaDesc();

    @Modifying(clearAutomatically = true)
    @Query("UPDATE Venta v SET v.estado = :anulada, v.stockDescontado = false WHERE v.idVenta = :id AND v.estado <> :anulada")
    int anular(Long id, EstadoVenta anulada);

    @Modifying(clearAutomatically = true)
    @Query("UPDATE Venta v SET v.propietario = :propietario WHERE v.idVenta = :id AND v.estado <> :anulada")
    int cambiarPropietario(Long id, Propietario propietario, EstadoVenta anulada);

    @Query("SELECT COALESCE(SUM(v.total), 0) FROM Venta v WHERE v.estado = :estado")
    BigDecimal sumarPorEstado(@Param("estado") EstadoVenta estado);
}
