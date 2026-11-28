package edu.modelos.nodocowork.dominio;

public class EstadoPendiente implements EstadoReserva {
    @Override public String nombre() { return "pendiente"; }
    @Override public boolean ocupaEspacio() { return true; }
    @Override public EstadoReserva confirmar() { return new EstadoConfirmada(); }
    @Override public EstadoReserva cancelar() { return new EstadoCancelada(); }
}