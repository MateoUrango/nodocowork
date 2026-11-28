package edu.modelos.nodocowork.dominio;

// Estado final: la reserva esta confirmada y pagada. No permite ninguna accion.
public class EstadoFinalizada implements EstadoReserva {
    @Override public String nombre() { return "finalizada"; }
    @Override public boolean ocupaEspacio() { return true; }
}