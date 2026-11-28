package edu.modelos.nodocowork.dominio;

public class ServicioCafe extends ServicioAdicional {
    public ServicioCafe(Cotizacion envuelta) { super(envuelta); }
    @Override protected String nombre() { return "cafe"; }
    @Override protected int costo() { return 20000; }
}