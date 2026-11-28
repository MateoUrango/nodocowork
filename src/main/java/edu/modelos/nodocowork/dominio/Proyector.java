package edu.modelos.nodocowork.dominio;

public class Proyector extends ServicioAdicional {
    public Proyector(Cotizacion envuelta) { super(envuelta); }
    @Override protected String nombre() { return "proyector"; }
    @Override protected int costo() { return 15000; }
}