package edu.modelos.nodocowork.web;

import edu.modelos.nodocowork.dominio.Espacio;

// JSON de salida de un espacio.
public record EspacioDto(String id, String nombre, String tipo, int capacidad, int precioHora) {

    public static EspacioDto desde(Espacio e) {
        return new EspacioDto(e.id(), e.nombre(), e.tipo(), e.capacidad(), e.precioHora());
    }
}