package com.restaurante.comidasrapidas_api.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import com.restaurante.comidasrapidas_api.model.Pedido;

public interface PedidoRepository extends JpaRepository<Pedido, Long> {
}