package com.restaurante.comidasrapidas_api.controller;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;

import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.restaurante.comidasrapidas_api.model.Pedido;
import com.restaurante.comidasrapidas_api.model.Producto;
import com.restaurante.comidasrapidas_api.service.RestauranteService;

@RestController
@RequestMapping("/api")
@CrossOrigin(origins = "*")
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

    // PUT http://localhost:8080/api/menu/1 (Editar producto)
    @PutMapping("/menu/{id}")
    public Producto editarProducto(@PathVariable Long id, @RequestBody Producto producto) {
        return service.actualizarProducto(id, producto);
    }

    // DELETE http://localhost:8080/api/menu/1 (Eliminar producto)
    @DeleteMapping("/menu/{id}")
    public void eliminarProducto(@PathVariable Long id) {
        service.eliminarProducto(id);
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

    // PUT http://localhost:8080/api/pedidos/1/estado?nuevoEstado=EN_PREPARACION
    @PutMapping("/pedidos/{id}/estado")
    public Pedido cambiarEstadoPedido(@PathVariable Long id, @RequestParam String nuevoEstado) {
        return service.actualizarEstadoPedido(id, nuevoEstado);
    }

    // GET http://localhost:8080/api/estadisticas
    @GetMapping("/estadisticas")
    public Map<String, Object> verEstadisticas() {
        return service.obtenerEstadisticas();
    }
    
     // GET http://localhost:8080/api/reportes?inicio=2026-12-01&fin=2026-12-31
    @GetMapping("/reportes")
    public Map<String, Object> verReportePorFechas(
            @RequestParam LocalDate inicio,
            @RequestParam LocalDate fin) {
        return service.obtenerReportePorFechas(inicio, fin);
    }

 // GET http://localhost:8080/api/auth/login
@GetMapping("/auth/login")
public Map<String, String> validarLogin(Authentication auth) {
    String rol = auth.getAuthorities().iterator().next().getAuthority().replace("ROLE_", "");
    return Map.of(
        "mensaje", "Autenticacion exitosa",
        "usuario", auth.getName(),
        "rol", rol
    );
}

}