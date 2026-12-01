package com.veterinary.pet.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import com.veterinary.pet.entity.Producto;

public interface ProductoRepository extends JpaRepository<Producto, Long> {
}
