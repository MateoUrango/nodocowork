package edu.modelos.nodocowork.dominio;

public class Grabacion extends ServicioAdicional {
    public Grabacion(Cotizacion envuelta) { super(envuelta); }
    @Override protected String nombre() { return "grabacion"; }
    @Override protected int costo() { return 50000; }
}