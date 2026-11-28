package edu.modelos.nodocowork.dominio;

import java.util.ArrayList;
import java.util.List;

// BUILDER: la reserva tiene muchos datos y varios son opcionales (servicios, notas).
// Se arma paso a paso y build() verifica lo obligatorio antes de crearla.
// Tambien sirve para reconstruir una reserva guardada (con id y estado).
public class ReservaBuilder {

    int id;                       // 0 = todavia no guardada
    Espacio espacio;
    Franja franja;
    int asistentes;
    String cliente;
    String tipoCliente = "ocasional";
    List<String> servicios = new ArrayList<>();
    String notas = "";
    String descripcion;
    int precio;
    String estado;                // null = pendiente

    public ReservaBuilder id(int id) { this.id = id; return this; }
    public ReservaBuilder espacio(Espacio espacio) { this.espacio = espacio; return this; }
    public ReservaBuilder franja(Franja franja) { this.franja = franja; return this; }
    public ReservaBuilder asistentes(int asistentes) { this.asistentes = asistentes; return this; }
    public ReservaBuilder cliente(String cliente) { this.cliente = cliente; return this; }
    public ReservaBuilder tipoCliente(String tipoCliente) { this.tipoCliente = tipoCliente; return this; }
    public ReservaBuilder servicios(List<String> servicios) { this.servicios = new ArrayList<>(servicios); return this; }
    public ReservaBuilder notas(String notas) { this.notas = (notas == null) ? "" : notas; return this; }
    public ReservaBuilder descripcion(String descripcion) { this.descripcion = descripcion; return this; }
    public ReservaBuilder precio(int precio) { this.precio = precio; return this; }
    public ReservaBuilder estado(String estado) { this.estado = estado; return this; }

    // Atajo: toma descripcion y precio de una cotizacion (Decorator + Strategy).
    public ReservaBuilder cotizacion(Cotizacion cotizacion) {
        return descripcion(cotizacion.descripcion()).precio(cotizacion.precio());
    }

    public Reserva build() {
        if (espacio == null || franja == null || descripcion == null) {
            throw new IllegalArgumentException("La reserva necesita espacio, franja y cotizacion");
        }
        if (cliente == null || cliente.isBlank()) {
            throw new IllegalArgumentException("El nombre del cliente es obligatorio");
        }
        if (cliente.length() > 100) {
            throw new IllegalArgumentException("El nombre del cliente admite maximo 100 caracteres");
        }
        if (notas.length() > 500) {
            throw new IllegalArgumentException("Las notas admiten maximo 500 caracteres");
        }
        return new Reserva(this);
    }
}