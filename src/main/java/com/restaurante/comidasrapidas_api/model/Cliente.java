package com.restaurante.comidasrapidas_api.model;

import jakarta.persistence.*;

@Entity
@Table(name = "clientes")
public class Cliente {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(unique = true, nullable = false)
    private String documento;

    @Column(nullable = false)
    private String tipoDocumento = "CC"; // CC, NIT, CE, PP

    @Column(nullable = false)
    private String nombre;

    private String telefono;
    private String correo;

    public Cliente() {}

    public Cliente(String documento, String tipoDocumento, String nombre, String telefono, String correo) {
        this.documento = documento;
        this.tipoDocumento = tipoDocumento;
        this.nombre = nombre;
        this.telefono = telefono;
        this.correo = correo;
    }

    public Long getId() { return id; }
    public String getDocumento() { return documento; }
    public String getTipoDocumento() { return tipoDocumento; }
    public String getNombre() { return nombre; }
    public String getTelefono() { return telefono; }
    public String getCorreo() { return correo; }

    public void setTipoDocumento(String tipoDocumento) { this.tipoDocumento = tipoDocumento; }
    public void setNombre(String nombre) { this.nombre = nombre; }
    public void setTelefono(String telefono) { this.telefono = telefono; }
    public void setCorreo(String correo) { this.correo = correo; }
}