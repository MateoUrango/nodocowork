package edu.modelos.nodocowork.dominio;

public class EstadoConfirmada implements EstadoReserva {
    @Override public String nombre() { return "confirmada"; }
    @Override public boolean ocupaEspacio() { return true; }
    @Override public EstadoReserva cancelar() { return new EstadoCancelada(); }
    @Override public EstadoReserva pagar() { return new EstadoFinalizada(); }
}