package edu.modelos.nodocowork.dominio;

// PUERTO: donde se anotan los avisos (eventos) de las reservas para poder armar el resumen.
// Hay una implementacion en memoria y otra en base de datos, para que el resumen no se
// pierda al reiniciar el servidor.
public interface RegistroEventos {

    void registrar(EventoReserva evento, int reservaId, int monto);

    // cuantas veces ocurrio ese evento
    int contar(EventoReserva evento);

    // suma de los montos de ese evento
    int totalMonto(EventoReserva evento);
}