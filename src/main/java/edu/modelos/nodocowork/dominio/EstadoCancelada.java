package edu.modelos.nodocowork.dominio;

// Estado final: no permite ninguna accion.
public class EstadoCancelada implements EstadoReserva {
    @Override public String nombre() { return "cancelada"; }
    @Override public boolean ocupaEspacio() { return false; }
}