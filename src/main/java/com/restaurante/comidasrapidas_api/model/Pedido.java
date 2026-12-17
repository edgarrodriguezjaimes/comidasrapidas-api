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

    private String nombreCliente;
    private String metodoPago;
    private String estado = "PENDIENTE";

    @OneToMany(cascade = CascadeType.ALL, fetch = FetchType.EAGER)
    @JoinColumn(name = "pedido_id")
    private List<DetallePedido> detalles;

    private double totalPagado;
    private LocalDateTime fecha;

    public Pedido() {}

    public Pedido(String nombreCliente, String metodoPago, List<DetallePedido> detalles, double totalPagado) {
        this.nombreCliente = nombreCliente;
        this.metodoPago = metodoPago;
        this.estado = "PENDIENTE";
        this.detalles = detalles;
        this.totalPagado = totalPagado;
        this.fecha = LocalDateTime.now();
    }

    public Long getId() { return id; }
    public String getNombreCliente() { return nombreCliente; }
    public String getMetodoPago() { return metodoPago; }
    public String getEstado() { return estado; }
    public void setEstado(String estado) { this.estado = estado; }
    public List<DetallePedido> getDetalles() { return detalles; }
    public double getTotalPagado() { return totalPagado; }
    public LocalDateTime getFecha() { return fecha; }
}