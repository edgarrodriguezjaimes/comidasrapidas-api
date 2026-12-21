package com.restaurante.comidasrapidas_api.model;

import java.time.LocalDateTime;
import java.util.List;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.OneToMany;
import jakarta.persistence.Table;

@Entity
@Table(name = "pedidos")
public class Pedido {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String numeroFactura;
    private String tipoDocumentoCliente;
    private String nombreCliente;
    private String documentoCliente;
    private String telefonoCliente;
    private String correoCliente;
    private String tipoImpuesto;
    private double tarifaImpuesto;
    private String metodoPago;
    private String estado = "PENDIENTE";
    private String atendidoPor;

    @OneToMany(cascade = CascadeType.ALL, fetch = FetchType.EAGER)
    @JoinColumn(name = "pedido_id")
    private List<DetallePedido> detalles;

    private double subtotal;
    private double descuento;
    private double valorIva;
    private double servicioVoluntario;
    private double totalPagado;
    private LocalDateTime fecha;

    public Pedido() {}

    public Pedido(String tipoDocumentoCliente, String nombreCliente, String documentoCliente,
                  String telefonoCliente, String correoCliente, String tipoImpuesto,
                  double tarifaImpuesto, String metodoPago, String atendidoPor,
                  List<DetallePedido> detalles, double subtotal, double descuento,
                  double valorIva, double servicioVoluntario, double totalPagado) {
        this.tipoDocumentoCliente = tipoDocumentoCliente;
        this.nombreCliente = nombreCliente;
        this.documentoCliente = documentoCliente;
        this.telefonoCliente = telefonoCliente;
        this.correoCliente = correoCliente;
        this.tipoImpuesto = tipoImpuesto;
        this.tarifaImpuesto = tarifaImpuesto;
        this.metodoPago = metodoPago;
        this.atendidoPor = atendidoPor;
        this.estado = "PENDIENTE";
        this.detalles = detalles;
        this.subtotal = subtotal;
        this.descuento = descuento;
        this.valorIva = valorIva;
        this.servicioVoluntario = servicioVoluntario;
        this.totalPagado = totalPagado;
        this.fecha = LocalDateTime.now();
    }

    public Long getId() { return id; }
    public String getNumeroFactura() { return numeroFactura; }
    public void setNumeroFactura(String numeroFactura) { this.numeroFactura = numeroFactura; }
    public String getTipoDocumentoCliente() { return tipoDocumentoCliente; }
    public String getNombreCliente() { return nombreCliente; }
    public String getDocumentoCliente() { return documentoCliente; }
    public String getTelefonoCliente() { return telefonoCliente; }
    public String getCorreoCliente() { return correoCliente; }
    public String getTipoImpuesto() { return tipoImpuesto; }
    public double getTarifaImpuesto() { return tarifaImpuesto; }
    public String getMetodoPago() { return metodoPago; }
    public String getEstado() { return estado; }
    public void setEstado(String estado) { this.estado = estado; }
    public String getAtendidoPor() { return atendidoPor; }
    public List<DetallePedido> getDetalles() { return detalles; }
    public double getSubtotal() { return subtotal; }
    public double getDescuento() { return descuento; }
    public double getValorIva() { return valorIva; }
    public double getServicioVoluntario() { return servicioVoluntario; }
    public double getTotalPagado() { return totalPagado; }
    public LocalDateTime getFecha() { return fecha; }
}
