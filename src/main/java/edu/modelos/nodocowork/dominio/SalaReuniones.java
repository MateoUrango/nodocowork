package edu.modelos.nodocowork.dominio;

public class SalaReuniones extends Espacio {
    public SalaReuniones(String id, String nombre) { super(id, nombre); }
    @Override public String tipo() { return "Sala de reuniones"; }
    @Override public int capacidad() { return 10; }
    @Override public int precioHora() { return 40000; }
}