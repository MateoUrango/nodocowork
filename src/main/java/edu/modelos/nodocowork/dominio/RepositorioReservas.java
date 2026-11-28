package edu.modelos.nodocowork.dominio;

import java.util.List;

// PUERTO de persistencia: el dominio define COMO quiere guardar y buscar reservas,
// sin saber si detras hay una lista en memoria o una base de datos.
// Las implementaciones viven fuera del dominio (o en RepositorioReservasMemoria para pruebas).
public interface RepositorioReservas {

    // Guarda la reserva. Si es nueva (id 0) le asigna su id; si ya existia, actualiza su estado.
    void guardar(Reserva reserva);

    // Devuelve la reserva o lanza NoEncontradoException.
    Reserva obtener(int id);

    // true si otra reserva que sigue ocupando el espacio se solapa con la franja
    boolean hayChoque(String espacioId, Franja franja);

    List<Reserva> todas();
}