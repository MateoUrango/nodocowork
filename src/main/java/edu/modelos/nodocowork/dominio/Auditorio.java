package edu.modelos.nodocowork.dominio;

public class Auditorio extends Espacio {
    public Auditorio(String id, String nombre) { super(id, nombre); }
    @Override public String tipo() { return "Auditorio"; }
    @Override public int capacidad() { return 100; }
    @Override public int precioHora() { return 150000; }
    @Override public int horasMinimas() { return 2; }   // regla propia del auditorio
}