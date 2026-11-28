package edu.modelos.nodocowork.persistencia;

import edu.modelos.nodocowork.dominio.EventoReserva;
import edu.modelos.nodocowork.dominio.RegistroEventos;
import org.springframework.stereotype.Repository;

// ADAPTADOR de base de datos para el puerto RegistroEventos del dominio.
@Repository
public class RegistroEventosJpa implements RegistroEventos {

    private final EventoJpaRepository jpa;

    public RegistroEventosJpa(EventoJpaRepository jpa) {
        this.jpa = jpa;
    }

    @Override
    public void registrar(EventoReserva evento, int reservaId, int monto) {
        jpa.save(new EventoEntidad(evento.name(), reservaId, monto));
    }

    @Override
    public int contar(EventoReserva evento) {
        return (int) jpa.countByTipo(evento.name());
    }

    @Override
    public int totalMonto(EventoReserva evento) {
        return (int) jpa.sumaMonto(evento.name());
    }
}