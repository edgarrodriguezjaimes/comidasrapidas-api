package com.restaurante.comidasrapidas_api.service;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.function.Function;
import java.util.stream.Collectors;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import com.restaurante.comidasrapidas_api.model.CierreCaja;
import com.restaurante.comidasrapidas_api.model.Cliente;
import com.restaurante.comidasrapidas_api.model.DetallePedido;
import com.restaurante.comidasrapidas_api.model.Pedido;
import com.restaurante.comidasrapidas_api.model.Producto;
import com.restaurante.comidasrapidas_api.model.Usuario;
import com.restaurante.comidasrapidas_api.repository.CierreCajaRepository;
import com.restaurante.comidasrapidas_api.repository.ClienteRepository;
import com.restaurante.comidasrapidas_api.repository.PedidoRepository;
import com.restaurante.comidasrapidas_api.repository.ProductoRepository;
import com.restaurante.comidasrapidas_api.repository.UsuarioRepository;

import jakarta.annotation.PostConstruct;

@Service
public class RestauranteService {

    private final ProductoRepository productoRepo;
    private final PedidoRepository pedidoRepo;
    private final UsuarioRepository usuarioRepo;
    private final CierreCajaRepository cierreCajaRepo;
    private final ClienteRepository clienteRepo;
    private final PasswordEncoder passwordEncoder;

    @Value("${restaurante.factura.prefijo:POS}")
    private String prefijoFactura;

    @Value("${restaurante.impuesto.regimen:INC}")
    private String regimenPorDefecto;

    @Value("${restaurante.impuesto.tarifa:0.08}")
    private double tarifaPorDefecto;

    public RestauranteService(ProductoRepository productoRepo,
                              PedidoRepository pedidoRepo,
                              UsuarioRepository usuarioRepo,
                              CierreCajaRepository cierreCajaRepo,
                              ClienteRepository clienteRepo,
                              PasswordEncoder passwordEncoder) {
        this.productoRepo = productoRepo;
        this.pedidoRepo = pedidoRepo;
        this.usuarioRepo = usuarioRepo;
        this.cierreCajaRepo = cierreCajaRepo;
        this.clienteRepo = clienteRepo;
        this.passwordEncoder = passwordEncoder;
    }

    @PostConstruct
    public void inicializarMenu() {
        if (productoRepo.count() == 0) {
            productoRepo.saveAll(List.of(
                new Producto("Hamburguesa Artesanal", 22000, "COMIDA", 20),
                new Producto("Perro Caliente Especial", 14000, "COMIDA", 20),
                new Producto("Limonada Natural", 6000, "BEBIDA", 30),
                new Producto("Gaseosa Personal", 4500, "BEBIDA", 30)
            ));
        }
    }

    // --- GESTIÓN DE CLIENTES (COMENSALES RECURRENTES) ---
    public Optional<Cliente> buscarClientePorDocumento(String documento) {
        if (documento == null || documento.isBlank()) {
            return Optional.empty();
        }
        return clienteRepo.findByDocumento(documento.trim());
    }

    private void guardarOActualizarCliente(String documento, String tipoDocumento,
                                           String nombre, String telefono, String correo) {
        if (documento == null || documento.isBlank() || "222222222222".equals(documento.trim())) {
            return;
        }
        String docLimpio = documento.trim();
        String tipoLimpio = (tipoDocumento == null || tipoDocumento.isBlank()) ? "CC" : tipoDocumento.trim().toUpperCase();
        String nombreLimpio = (nombre == null || nombre.isBlank()) ? "Cliente" : nombre.trim();
        String telLimpio = telefono == null ? "" : telefono.trim();
        String correoLimpio = correo == null ? "" : correo.trim();

        Optional<Cliente> existenteOpt = clienteRepo.findByDocumento(docLimpio);
        if (existenteOpt.isPresent()) {
            Cliente existente = existenteOpt.get();
            existente.setTipoDocumento(tipoLimpio);
            existente.setNombre(nombreLimpio);
            existente.setTelefono(telLimpio);
            existente.setCorreo(correoLimpio);
            clienteRepo.save(existente);
        } else {
            clienteRepo.save(new Cliente(docLimpio, tipoLimpio, nombreLimpio, telLimpio, correoLimpio));
        }
    }

    // --- GESTIÓN DE PRODUCTOS E INVENTARIO ---
    public List<Producto> obtenerMenu() {
        return productoRepo.findAll();
    }

    public Producto agregarProductoAlMenu(Producto nuevo) {
        return productoRepo.save(nuevo);
    }

    public Producto actualizarProducto(Long id, Producto datos) {
        Producto existente = productoRepo.findById(id).orElseThrow();
        existente.setNombre(datos.getNombre());
        existente.setPrecio(datos.getPrecio());
        existente.setCategoria(datos.getCategoria());
        existente.setStock(datos.getStock());
        return productoRepo.save(existente);
    }

    public void eliminarProducto(Long id) {
        productoRepo.deleteById(id);
    }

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
        Usuario nuevo = new Usuario(
                username.trim().toLowerCase(),
                passwordEncoder.encode(password),
                rol.toUpperCase()
        );
        return usuarioRepo.save(nuevo);
    }

    public void eliminarEmpleado(Long id) {
        usuarioRepo.deleteById(id);
    }

    // --- PEDIDOS, FACTURACIÓN COLOMBIA, STOCK Y CÁLCULOS FISCALES ---
    @Transactional
    public Pedido crearPedido(String tipoDocumento, String cliente, String documento,
                              String telefono, String correo, String regimenImpuesto,
                              String metodoPago, boolean incluirServicio,
                              String atendidoPor, List<Long> idsProductos) {
        Map<Long, Long> conteoPorId = idsProductos.stream()
                .collect(Collectors.groupingBy(Function.identity(), Collectors.counting()));

        List<DetallePedido> detalles = new ArrayList<>();
        double subtotal = 0;

        for (Map.Entry<Long, Long> entrada : conteoPorId.entrySet()) {
            Producto prod = productoRepo.findById(entrada.getKey()).orElseThrow();
            int cantidad = entrada.getValue().intValue();

            if (prod.getStock() < cantidad) {
                throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Stock insuficiente para " + prod.getNombre() + " (disponible: " + prod.getStock() + ")"
                );
            }

            prod.setStock(prod.getStock() - cantidad);
            productoRepo.save(prod);

            detalles.add(new DetallePedido(prod, cantidad));
            subtotal += prod.getPrecio() * cantidad;
        }

        String regimenActivo = (regimenImpuesto == null || regimenImpuesto.isBlank())
                ? regimenPorDefecto
                : regimenImpuesto.trim().toUpperCase();

        boolean esNoResponsable = "NO_RESPONSABLE".equals(regimenActivo);
        double tarifaAplicada = esNoResponsable ? 0.0 : tarifaPorDefecto;
        String etiquetaImpuesto = esNoResponsable
                ? "NO RESPONSABLE 0%"
                : String.format("INC %.0f%%", tarifaAplicada * 100);

        double descuento = "EFECTIVO".equalsIgnoreCase(metodoPago) ? subtotal * 0.10 : 0.0;
        double baseGravable = subtotal - descuento;
        double valorImpuesto = baseGravable * tarifaAplicada;
        double servicioVoluntario = incluirServicio ? baseGravable * 0.10 : 0.0;
        double totalFinal = baseGravable + valorImpuesto + servicioVoluntario;

        boolean esConsumidorFinal = (documento == null || documento.isBlank() || "222222222222".equals(documento.trim()));
        String docFinal = esConsumidorFinal ? "222222222222" : documento.trim();
        String tipoDocFinal = esConsumidorFinal ? "CC"
                : ((tipoDocumento == null || tipoDocumento.isBlank()) ? "CC" : tipoDocumento.trim().toUpperCase());
        String nombreFinal = (cliente == null || cliente.isBlank())
                ? "Consumidor Final"
                : cliente.trim();
        String telFinal = telefono == null ? "" : telefono.trim();
        String correoFinal = correo == null ? "" : correo.trim();

        if (!esConsumidorFinal) {
            guardarOActualizarCliente(docFinal, tipoDocFinal, nombreFinal, telFinal, correoFinal);
        }

        Pedido nuevoPedido = new Pedido(
                tipoDocFinal, nombreFinal, docFinal, telFinal, correoFinal,
                etiquetaImpuesto, tarifaAplicada, metodoPago.toUpperCase(),
                atendidoPor, detalles, subtotal, descuento, valorImpuesto,
                servicioVoluntario, totalFinal
        );

        Pedido guardado = pedidoRepo.save(nuevoPedido);
        guardado.setNumeroFactura(String.format("%s-%06d", prefijoFactura, guardado.getId()));
        return pedidoRepo.save(guardado);
    }

    public List<Pedido> obtenerHistorial() {
        return pedidoRepo.findAll();
    }

    public Pedido actualizarEstadoPedido(Long id, String nuevoEstado) {
        Pedido pedido = pedidoRepo.findById(id).orElseThrow();
        pedido.setEstado(nuevoEstado.toUpperCase());
        return pedidoRepo.save(pedido);
    }

    // --- ESTADÍSTICAS Y REPORTES ---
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
        List<Pedido> filtrados = pedidoRepo.findByFechaBetween(
                fechaInicio.atStartOfDay(),
                fechaFin.atTime(LocalTime.MAX)
        );
        double ingresos = filtrados.stream().mapToDouble(Pedido::getTotalPagado).sum();
        double promedio = filtrados.stream().mapToDouble(Pedido::getTotalPagado).average().orElse(0.0);

        return Map.of(
                "pedidos", filtrados,
                "totalPedidos", filtrados.size(),
                "ingresosTotales", ingresos,
                "ticketPromedio", promedio
        );
    }

    // --- CIERRE DE CAJA DIARIO ---
    public Map<String, Object> obtenerResumenCajaHoy() {
        LocalDate hoy = LocalDate.now();
        List<Pedido> pedidosHoy = pedidoRepo.findByFechaBetween(
                hoy.atStartOfDay(),
                hoy.atTime(LocalTime.MAX)
        );

        double efectivo = pedidosHoy.stream()
                .filter(p -> "EFECTIVO".equalsIgnoreCase(p.getMetodoPago()))
                .mapToDouble(Pedido::getTotalPagado)
                .sum();
        double tarjeta = pedidosHoy.stream()
                .filter(p -> !"EFECTIVO".equalsIgnoreCase(p.getMetodoPago()))
                .mapToDouble(Pedido::getTotalPagado)
                .sum();
        double iva = pedidosHoy.stream().mapToDouble(Pedido::getValorIva).sum();
        double servicio = pedidosHoy.stream().mapToDouble(Pedido::getServicioVoluntario).sum();

        return Map.of(
                "fecha", hoy.toString(),
                "totalPedidos", pedidosHoy.size(),
                "totalEfectivoSistema", efectivo,
                "totalTarjetaSistema", tarjeta,
                "totalIva", iva,
                "totalServicio", servicio,
                "totalGeneral", efectivo + tarjeta
        );
    }

    public CierreCaja registrarCierreCaja(double efectivoContado, String usuario) {
        Map<String, Object> r = obtenerResumenCajaHoy();
        CierreCaja cierre = new CierreCaja(
                LocalDate.now(),
                usuario,
                (int) r.get("totalPedidos"),
                (double) r.get("totalEfectivoSistema"),
                (double) r.get("totalTarjetaSistema"),
                (double) r.get("totalIva"),
                (double) r.get("totalServicio"),
                efectivoContado
        );
        return cierreCajaRepo.save(cierre);
    }

    public List<CierreCaja> listarCierresCaja() {
        return cierreCajaRepo.findAll();
    }
}