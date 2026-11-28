package edu.modelos.nodocowork.dominio;

public class TarifaPorHora implements Tarifa {
    @Override public String nombre() { return "por hora"; }

    @Override public int calcular(Espacio espacio, Franja franja) {
        return espacio.precioHora() * franja.horas();
    }
}