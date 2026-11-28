package edu.modelos.nodocowork.dominio;

public class Escritorio extends Espacio {
    public Escritorio(String id, String nombre) { super(id, nombre); }
    @Override public String tipo() { return "Escritorio"; }
    @Override public int capacidad() { return 1; }
    @Override public int precioHora() { return 8000; }
}