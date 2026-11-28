package edu.modelos.nodocowork.dominio;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicInteger;

// Implementacion en memoria: la usan App.java y las pruebas del dominio (no necesitan base de datos).
public class RepositorioReservasMemoria implements RepositorioReservas {

    private final Map<Integer, Reserva> reservas = new ConcurrentHashMap<>();
    private final AtomicInteger consecutivo = new AtomicInteger();

    @Override
    public void guardar(Reserva reserva) {
        if (reserva.id() == 0) {
            reserva.asignarId(consecutivo.incrementAndGet());
        }
        reservas.put(reserva.id(), reserva);
    }

    @Override
    public Reserva obtener(int id) {
        Reserva reserva = reservas.get(id);
        if (reserva == null) {
            throw new NoEncontradoException("Reserva no existe: " + id);
        }
        return reserva;
    }

    @Override
    public boolean hayChoque(String espacioId, Franja franja) {
        return reservas.values().stream().anyMatch(r ->
                r.espacio().id().equals(espacioId) && r.ocupaEspacio() && r.franja().seSolapaCon(franja));
    }

    @Override
    public List<Reserva> todas() {
        List<Reserva> lista = new ArrayList<>(reservas.values());
        lista.sort(Comparator.comparingInt(Reserva::id));
        return lista;
    }
}