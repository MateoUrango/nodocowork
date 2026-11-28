package edu.modelos.nodocowork.dominio;

import java.util.EnumMap;
import java.util.Map;

public class RegistroEventosMemoria implements RegistroEventos {

    private final Map<EventoReserva, Integer> conteos = new EnumMap<>(EventoReserva.class);
    private final Map<EventoReserva, Integer> montos = new EnumMap<>(EventoReserva.class);

    @Override
    public synchronized void registrar(EventoReserva evento, int reservaId, int monto) {
        conteos.merge(evento, 1, Integer::sum);
        montos.merge(evento, monto, Integer::sum);
    }

    @Override
    public synchronized int contar(EventoReserva evento) {
        return conteos.getOrDefault(evento, 0);
    }

    @Override
    public synchronized int totalMonto(EventoReserva evento) {
        return montos.getOrDefault(evento, 0);
    }
}