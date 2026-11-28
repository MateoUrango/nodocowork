package edu.modelos.nodocowork.dominio;

public class TecnicoApoyo extends ServicioAdicional {
    public TecnicoApoyo(Cotizacion envuelta) { super(envuelta); }
    @Override protected String nombre() { return "tecnico de apoyo"; }
    @Override protected int costo() { return 80000; }
}