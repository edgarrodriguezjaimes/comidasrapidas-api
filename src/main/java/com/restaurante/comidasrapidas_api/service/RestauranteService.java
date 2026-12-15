package com.restaurante.comidasrapidas_api.service;

import java.util.List;
import java.util.Map;

import org.springframework.stereotype.Service;

import com.restaurante.comidasrapidas_api.model.Pedido;
import com.restaurante.comidasrapidas_api.model.Producto;
import com.restaurante.comidasrapidas_api.repository.PedidoRepository;
import com.restaurante.comidasrapidas_api.repository.ProductoRepository;

import jakarta.annotation.PostConstruct;

@Service
public class RestauranteService {

    private final ProductoRepository productoRepo;
    private final PedidoRepository pedidoRepo;

    public RestauranteService(ProductoRepository productoRepo, PedidoRepository pedidoRepo) {
        this.productoRepo = productoRepo;
        this.pedidoRepo = pedidoRepo;
    }

    // Se ejecuta al arrancar: si la tabla está vacía, inserta el menú inicial
    @PostConstruct
    public void inicializarMenu() {
        if (productoRepo.count() == 0) {
            productoRepo.saveAll(List.of(
                new Producto("Hamburguesa Artesanal", 22000, "COMIDA"),
                new Producto("Perro Caliente Especial", 14000, "COMIDA"),
                new Producto("Limonada Natural", 6000, "BEBIDA"),
                new Producto("Gaseosa Personal", 4500, "BEBIDA")
            ));
        }
    }

    public List<Producto> obtenerMenu() {
        return productoRepo.findAll();
    }

    public Producto agregarProductoAlMenu(Producto nuevo) {
        return productoRepo.save(nuevo);
    }

    public Pedido crearPedido(String cliente, String metodoPago, List<Long> idsProductos) {
        List<Producto> seleccionados = productoRepo.findAllById(idsProductos);

        double subtotal = seleccionados.stream()
                .mapToDouble(Producto::getPrecio)
                .sum();

        double totalFinal = "EFECTIVO".equalsIgnoreCase(metodoPago) ? subtotal * 0.90 : subtotal;

        Pedido nuevoPedido = new Pedido(cliente, metodoPago.toUpperCase(), seleccionados, totalFinal);
        return pedidoRepo.save(nuevoPedido); // Guarda en la base de datos real
    }

    public List<Pedido> obtenerHistorial() {
        return pedidoRepo.findAll();
    }

    public Map<String, Object> obtenerEstadisticas() {
        List<Pedido> todos = pedidoRepo.findAll();

        double ingresosTotales = todos.stream()
                .mapToDouble(Pedido::getTotalPagado)
                .sum();

        double ticketPromedio = todos.stream()
                .mapToDouble(Pedido::getTotalPagado)
                .average()
                .orElse(0.0);

        return Map.of(
                "totalPedidos", todos.size(),
                "ingresosTotales", ingresosTotales,
                "ticketPromedio", ticketPromedio
        );
    }
}