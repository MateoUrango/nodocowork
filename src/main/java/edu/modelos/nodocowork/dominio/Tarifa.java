package edu.modelos.nodocowork.dominio;

// STRATEGY: la forma de cobrar. Cada implementacion es una politica intercambiable.
public interface Tarifa {
    String nombre();

    int calcular(Espacio espacio, Franja franja);
}