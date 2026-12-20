package com.restaurante.comidasrapidas_api.controller;

import com.restaurante.comidasrapidas_api.model.CierreCaja;
import com.restaurante.comidasrapidas_api.model.Pedido;
import com.restaurante.comidasrapidas_api.model.Producto;
import com.restaurante.comidasrapidas_api.model.Usuario;
import com.restaurante.comidasrapidas_api.service.RestauranteService;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api")
@CrossOrigin(origins = "*")
public class RestauranteController {

    private final RestauranteService service;

    public RestauranteController(RestauranteService service) {
        this.service = service;
    }

    // --- AUTENTICACIÓN ---
    @GetMapping("/auth/login")
    public Map<String, String> validarLogin(Authentication auth) {
        String rol = auth.getAuthorities().iterator().next().getAuthority().replace("ROLE_", "");
        return Map.of(
            "mensaje", "Autenticacion exitosa",
            "usuario", auth.getName(),
            "rol", rol
        );
    }

    // --- MENÚ ---
    @GetMapping("/menu")
    public List<Producto> verMenu() {
        return service.obtenerMenu();
    }

    @PostMapping("/menu")
    public Producto agregarProducto(@RequestBody Producto producto) {
        return service.agregarProductoAlMenu(producto);
    }

    @PutMapping("/menu/{id}")
    public Producto editarProducto(@PathVariable Long id, @RequestBody Producto producto) {
        return service.actualizarProducto(id, producto);
    }

    @DeleteMapping("/menu/{id}")
    public void eliminarProducto(@PathVariable Long id) {
        service.eliminarProducto(id);
    }

    // --- PEDIDOS Y FACTURACIÓN ---
    @PostMapping("/pedidos")
    public Pedido registrarPedido(
            @RequestParam String cliente,
            @RequestParam(required = false, defaultValue = "") String documento,
            @RequestParam String metodoPago,
            @RequestParam(defaultValue = "false") boolean incluirServicio,
            Authentication auth,
            @RequestBody List<Long> idsProductos) {
        return service.crearPedido(cliente, documento, metodoPago, incluirServicio, auth.getName(), idsProductos);
    }

    @GetMapping("/pedidos")
    public List<Pedido> verHistorial() {
        return service.obtenerHistorial();
    }

    @PutMapping("/pedidos/{id}/estado")
    public Pedido cambiarEstadoPedido(@PathVariable Long id, @RequestParam String nuevoEstado) {
        return service.actualizarEstadoPedido(id, nuevoEstado);
    }

    // --- EMPLEADOS ---
    @GetMapping("/empleados")
    public List<Map<String, Object>> verEmpleados() {
        return service.listarEmpleados();
    }

    @PostMapping("/empleados")
    public Usuario registrarEmpleado(@RequestBody Map<String, String> body) {
        return service.crearEmpleado(body.get("username"), body.get("password"), body.get("rol"));
    }

    @DeleteMapping("/empleados/{id}")
    public void borrarEmpleado(@PathVariable Long id) {
        service.eliminarEmpleado(id);
    }

    // --- ESTADÍSTICAS Y REPORTES ---
    @GetMapping("/estadisticas")
    public Map<String, Object> verEstadisticas() {
        return service.obtenerEstadisticas();
    }

    @GetMapping("/reportes")
    public Map<String, Object> verReportePorFechas(
            @RequestParam LocalDate inicio,
            @RequestParam LocalDate fin) {
        return service.obtenerReportePorFechas(inicio, fin);
    }

    // --- CAJA Y ARQUEO DIARIO ---
    @GetMapping("/caja/resumen")
    public Map<String, Object> verResumenCaja() {
        return service.obtenerResumenCajaHoy();
    }

    @GetMapping("/caja/cierres")
    public List<CierreCaja> verCierresCaja() {
        return service.listarCierresCaja();
    }

    @PostMapping("/caja/cerrar")
    public CierreCaja cerrarCaja(@RequestBody Map<String, Double> body, Authentication auth) {
        double efectivoContado = body.getOrDefault("efectivoContado", 0.0);
        return service.registrarCierreCaja(efectivoContado, auth.getName());
    }
}