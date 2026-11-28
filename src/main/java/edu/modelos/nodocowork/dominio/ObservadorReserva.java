package edu.modelos.nodocowork.dominio;

// OBSERVER: quien quiera enterarse de lo que pasa con las reservas implementa esta interfaz.
public interface ObservadorReserva {
    void alOcurrir(EventoReserva evento, Reserva reserva);
}