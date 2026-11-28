package edu.modelos.nodocowork.dominio;

// Los miembros pagan el 75 % de la tarifa por hora (25 % de descuento).
public class TarifaMembresia implements Tarifa {
    @Override public String nombre() { return "membresia (-25%)"; }

    @Override public int calcular(Espacio espacio, Franja franja) {
        return espacio.precioHora() * franja.horas() * 75 / 100;
    }
}