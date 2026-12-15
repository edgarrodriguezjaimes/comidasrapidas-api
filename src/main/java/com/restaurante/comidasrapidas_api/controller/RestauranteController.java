package com.restaurante.comidasrapidas_api.controller;

import com.restaurante.comidasrapidas_api.model.Pedido;
import com.restaurante.comidasrapidas_api.model.Producto;
import com.restaurante.comidasrapidas_api.service.RestauranteService;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api")
@CrossOrigin(origins = "*") // Permite que luego Angular se conecte sin bloqueos
public class RestauranteController {

    private final RestauranteService service;

    public RestauranteController(RestauranteService service) {
        this.service = service;
    }

    // GET http://localhost:8080/api/menu
    @GetMapping("/menu")
    public List<Producto> verMenu() {
        return service.obtenerMenu();
    }

    // POST http://localhost:8080/api/menu
    @PostMapping("/menu")
    public Producto agregarProducto(@RequestBody Producto producto) {
        return service.agregarProductoAlMenu(producto);
    }

    // POST http://localhost:8080/api/pedidos?cliente=Edgar&metodoPago=EFECTIVO
    @PostMapping("/pedidos")
    public Pedido registrarPedido(
            @RequestParam String cliente,
            @RequestParam String metodoPago,
            @RequestBody List<Long> idsProductos) {
        return service.crearPedido(cliente, metodoPago, idsProductos);
    }

    // GET http://localhost:8080/api/pedidos
    @GetMapping("/pedidos")
    public List<Pedido> verHistorial() {
        return service.obtenerHistorial();
    }

    // GET http://localhost:8080/api/estadisticas
    @GetMapping("/estadisticas")
    public Map<String, Object> verEstadisticas() {
        return service.obtenerEstadisticas();
    }
}