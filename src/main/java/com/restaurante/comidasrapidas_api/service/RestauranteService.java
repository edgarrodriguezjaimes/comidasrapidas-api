package com.restaurante.comidasrapidas_api.service;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import com.restaurante.comidasrapidas_api.model.DetallePedido;
import com.restaurante.comidasrapidas_api.model.Pedido;
import com.restaurante.comidasrapidas_api.model.Producto;
import com.restaurante.comidasrapidas_api.model.Usuario;
import com.restaurante.comidasrapidas_api.repository.PedidoRepository;
import com.restaurante.comidasrapidas_api.repository.ProductoRepository;
import com.restaurante.comidasrapidas_api.repository.UsuarioRepository;

import jakarta.annotation.PostConstruct;

@Service
public class RestauranteService {

    private final ProductoRepository productoRepo;
    private final PedidoRepository pedidoRepo;
    private final UsuarioRepository usuarioRepo;
    private final PasswordEncoder passwordEncoder;

    public RestauranteService(ProductoRepository productoRepo, PedidoRepository pedidoRepo,
                              UsuarioRepository usuarioRepo, PasswordEncoder passwordEncoder) {
        this.productoRepo = productoRepo;
        this.pedidoRepo = pedidoRepo;
        this.usuarioRepo = usuarioRepo;
        this.passwordEncoder = passwordEncoder;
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

    // --- GESTIÓN DE PRODUCTOS ---
    public List<Producto> obtenerMenu() { return productoRepo.findAll(); }
    public Producto agregarProductoAlMenu(Producto nuevo) { return productoRepo.save(nuevo); }
    public Producto actualizarProducto(Long id, Producto datos) {
        Producto existente = productoRepo.findById(id).orElseThrow();
        existente.setNombre(datos.getNombre());
        existente.setPrecio(datos.getPrecio());
        existente.setCategoria(datos.getCategoria());
        return productoRepo.save(existente);
    }
    public void eliminarProducto(Long id) { productoRepo.deleteById(id); }

    // --- GESTIÓN DE EMPLEADOS ---
    public List<Map<String, Object>> listarEmpleados() {
        return usuarioRepo.findAll().stream()
                .map(u -> Map.<String, Object>of(
                        "id", u.getId(),
                        "username", u.getUsername(),
                        "rol", u.getRol()
                ))
                .collect(Collectors.toList());
    }

    public Usuario crearEmpleado(String username, String password, String rol) {
        if (usuarioRepo.findByUsername(username).isPresent()) {
            throw new RuntimeException("El usuario ya existe");
        }
        Usuario nuevo = new Usuario(username.trim().toLowerCase(), passwordEncoder.encode(password), rol.toUpperCase());
        return usuarioRepo.save(nuevo);
    }

    public void eliminarEmpleado(Long id) {
        usuarioRepo.deleteById(id);
    }

    // --- PEDIDOS Y CÁLCULOS FISCALES ---
    public Pedido crearPedido(String cliente, String documento, String metodoPago,
                              boolean incluirServicio, String atendidoPor, List<Long> idsProductos) {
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

        double descuento = "EFECTIVO".equalsIgnoreCase(metodoPago) ? subtotal * 0.10 : 0.0;
        double baseGravable = subtotal - descuento;
        double valorIva = baseGravable * 0.19; // IVA 19%
        double servicioVoluntario = incluirServicio ? baseGravable * 0.10 : 0.0; // 10% Servicio opcional
        double totalFinal = baseGravable + valorIva + servicioVoluntario;

        String docFinal = (documento == null || documento.isBlank()) ? "222222222222 (Consumidor Final)" : documento.trim();

        Pedido nuevoPedido = new Pedido(
                cliente, docFinal, metodoPago.toUpperCase(), atendidoPor,
                detalles, subtotal, descuento, valorIva, servicioVoluntario, totalFinal
        );
        return pedidoRepo.save(nuevoPedido);
    }

    public List<Pedido> obtenerHistorial() { return pedidoRepo.findAll(); }

    public Pedido actualizarEstadoPedido(Long id, String nuevoEstado) {
        Pedido pedido = pedidoRepo.findById(id).orElseThrow();
        pedido.setEstado(nuevoEstado.toUpperCase());
        return pedidoRepo.save(pedido);
    }

    // --- ESTADÍSTICAS GENERALES Y POR EMPLEADO ---
    public Map<String, Object> obtenerEstadisticas() {
        List<Pedido> todos = pedidoRepo.findAll();
        double ingresosTotales = todos.stream().mapToDouble(Pedido::getTotalPagado).sum();
        double ticketPromedio = todos.stream().mapToDouble(Pedido::getTotalPagado).average().orElse(0.0);

        Map<String, Double> ventasPorEmpleado = todos.stream()
                .collect(Collectors.groupingBy(
                        p -> p.getAtendidoPor() != null ? p.getAtendidoPor() : "Sin asignar",
                        Collectors.summingDouble(Pedido::getTotalPagado)
                ));

        Map<String, Long> pedidosPorEmpleado = todos.stream()
                .collect(Collectors.groupingBy(
                        p -> p.getAtendidoPor() != null ? p.getAtendidoPor() : "Sin asignar",
                        Collectors.counting()
                ));

        List<Map<String, Object>> rankingEmpleados = new ArrayList<>();
        for (String emp : ventasPorEmpleado.keySet()) {
            rankingEmpleados.add(Map.of(
                    "empleado", emp,
                    "cantidadPedidos", pedidosPorEmpleado.getOrDefault(emp, 0L),
                    "totalVendido", ventasPorEmpleado.getOrDefault(emp, 0.0)
            ));
        }

        return Map.of(
                "totalPedidos", todos.size(),
                "ingresosTotales", ingresosTotales,
                "ticketPromedio", ticketPromedio,
                "ventasPorEmpleado", rankingEmpleados
        );
    }

    public Map<String, Object> obtenerReportePorFechas(LocalDate fechaInicio, LocalDate fechaFin) {
        List<Pedido> filtrados = pedidoRepo.findByFechaBetween(fechaInicio.atStartOfDay(), fechaFin.atTime(LocalTime.MAX));
        double ingresos = filtrados.stream().mapToDouble(Pedido::getTotalPagado).sum();
        double promedio = filtrados.stream().mapToDouble(Pedido::getTotalPagado).average().orElse(0.0);

        return Map.of(
                "pedidos", filtrados,
                "totalPedidos", filtrados.size(),
                "ingresosTotales", ingresos,
                "ticketPromedio", promedio
        );
    }
}