package com.restaurante.comidasrapidas_api.service;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

import org.springframework.stereotype.Service;

import com.restaurante.comidasrapidas_api.model.DetallePedido;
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

    public Producto actualizarProducto(Long id, Producto datosActualizados) {
        Producto existente = productoRepo.findById(id).orElseThrow();
        existente.setNombre(datosActualizados.getNombre());
        existente.setPrecio(datosActualizados.getPrecio());
        existente.setCategoria(datosActualizados.getCategoria());
        return productoRepo.save(existente);
    }

    public void eliminarProducto(Long id) {
        productoRepo.deleteById(id);
    }

    public Pedido crearPedido(String cliente, String metodoPago, List<Long> idsProductos) {
        Map<Long, Long> conteoPorId = idsProductos.stream()
                .collect(Collectors.groupingBy(Function.identity(), Collectors.counting()));

        List<DetallePedido> detalles = new ArrayList<>();
        double subtotal = 0;

        for (Map.Entry<Long, Long> entrada : conteoPorId.entrySet()) {
            Producto prod = productoRepo.findById(entrada.getKey()).orElseThrow();
            int cantidad = entrada.getValue().intValue();
            
            detalles.add(new DetallePedido(prod, cantidad));
            subtotal += prod.getPrecio() * cantidad;
        }

        double totalFinal = "EFECTIVO".equalsIgnoreCase(metodoPago) ? subtotal * 0.90 : subtotal;

        Pedido nuevoPedido = new Pedido(cliente, metodoPago.toUpperCase(), detalles, totalFinal);
        return pedidoRepo.save(nuevoPedido);
    }

    public List<Pedido> obtenerHistorial() {
        return pedidoRepo.findAll();
    }

    public Pedido actualizarEstadoPedido(Long id, String nuevoEstado) {
        Pedido pedido = pedidoRepo.findById(id).orElseThrow();
        pedido.setEstado(nuevoEstado.toUpperCase());
        return pedidoRepo.save(pedido);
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

    public Map<String, Object> obtenerReportePorFechas(LocalDate fechaInicio, LocalDate fechaFin) {
        LocalDateTime inicioDia = fechaInicio.atStartOfDay();
        LocalDateTime finDia = fechaFin.atTime(LocalTime.MAX);

        List<Pedido> pedidosFiltrados = pedidoRepo.findByFechaBetween(inicioDia, finDia);

        double ingresos = pedidosFiltrados.stream()
                .mapToDouble(Pedido::getTotalPagado)
                .sum();

        double promedio = pedidosFiltrados.stream()
                .mapToDouble(Pedido::getTotalPagado)
                .average()
                .orElse(0.0);

        return Map.of(
                "pedidos", pedidosFiltrados,
                "totalPedidos", pedidosFiltrados.size(),
                "ingresosTotales", ingresos,
                "ticketPromedio", promedio
        );
    }
}