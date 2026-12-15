package com.restaurante.comidasrapidas_api.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import com.restaurante.comidasrapidas_api.model.Producto;

public interface ProductoRepository extends JpaRepository<Producto, Long> {
}