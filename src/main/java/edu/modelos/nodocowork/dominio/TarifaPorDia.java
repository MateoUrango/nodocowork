package edu.modelos.nodocowork.dominio;

// Tarifa diaria: nunca se cobran mas de 6 horas, aunque se use el espacio todo el dia.
public class TarifaPorDia implements Tarifa {
    private static final int TOPE_HORAS = 6;

    @Override public String nombre() { return "por dia (tope " + TOPE_HORAS + " h)"; }

    @Override public int calcular(Espacio espacio, Franja franja) {
        return espacio.precioHora() * Math.min(franja.horas(), TOPE_HORAS);
    }
}