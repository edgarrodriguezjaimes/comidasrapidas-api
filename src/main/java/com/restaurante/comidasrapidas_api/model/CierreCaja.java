package com.restaurante.comidasrapidas_api.model;

import jakarta.persistence.*;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Entity
@Table(name = "cierres_caja")
public class CierreCaja {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private LocalDate fechaCaja;
    private LocalDateTime fechaHoraCierre;
    private String cerradoPor;
    private int totalPedidos;
    private double totalEfectivoSistema;
    private double totalTarjetaSistema;
    private double totalIva;
    private double totalServicio;
    private double efectivoContado;
    private double diferenciaEfectivo;

    public CierreCaja() {}

    public CierreCaja(LocalDate fechaCaja, String cerradoPor, int totalPedidos,
                      double totalEfectivoSistema, double totalTarjetaSistema,
                      double totalIva, double totalServicio, double efectivoContado) {
        this.fechaCaja = fechaCaja;
        this.fechaHoraCierre = LocalDateTime.now();
        this.cerradoPor = cerradoPor;
        this.totalPedidos = totalPedidos;
        this.totalEfectivoSistema = totalEfectivoSistema;
        this.totalTarjetaSistema = totalTarjetaSistema;
        this.totalIva = totalIva;
        this.totalServicio = totalServicio;
        this.efectivoContado = efectivoContado;
        this.diferenciaEfectivo = efectivoContado - totalEfectivoSistema;
    }

    public Long getId() { return id; }
    public LocalDate getFechaCaja() { return fechaCaja; }
    public LocalDateTime getFechaHoraCierre() { return fechaHoraCierre; }
    public String getCerradoPor() { return cerradoPor; }
    public int getTotalPedidos() { return totalPedidos; }
    public double getTotalEfectivoSistema() { return totalEfectivoSistema; }
    public double getTotalTarjetaSistema() { return totalTarjetaSistema; }
    public double getTotalIva() { return totalIva; }
    public double getTotalServicio() { return totalServicio; }
    public double getEfectivoContado() { return efectivoContado; }
    public double getDiferenciaEfectivo() { return diferenciaEfectivo; }
}