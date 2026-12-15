package com.restaurante.comidasrapidas_api.model;

import java.time.LocalDateTime;
import java.util.List;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.ManyToMany;
import jakarta.persistence.Table;

@Entity
@Table(name = "pedidos")
public class Pedido {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String nombreCliente;
    private String metodoPago;

    @ManyToMany
    private List<Producto> productos;

    private double totalPagado;
    private LocalDateTime fecha;

    public Pedido() {}

    public Pedido(String nombreCliente, String metodoPago, List<Producto> productos, double totalPagado) {
        this.nombreCliente = nombreCliente;
        this.metodoPago = metodoPago;
        this.productos = productos;
        this.totalPagado = totalPagado;
        this.fecha = LocalDateTime.now();
    }

    public Long getId() { return id; }
    public String getNombreCliente() { return nombreCliente; }
    public String getMetodoPago() { return metodoPago; }
    public List<Producto> getProductos() { return productos; }
    public double getTotalPagado() { return totalPagado; }
    public LocalDateTime getFecha() { return fecha; }
}