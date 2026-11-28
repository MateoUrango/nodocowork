package edu.modelos.nodocowork.dominio;

import java.util.Map;
import java.util.function.Supplier;

// Reconstruye el objeto State a partir de su nombre. Se usa al leer una reserva guardada
// (la base de datos solo guarda el texto "confirmada", no el objeto).
public final class EstadosReserva {

    private static final Map<String, Supplier<EstadoReserva>> ESTADOS = Map.of(
            "pendiente", EstadoPendiente::new,
            "confirmada", EstadoConfirmada::new,
            "cancelada", EstadoCancelada::new,
            "finalizada", EstadoFinalizada::new);

    private EstadosReserva() { }

    public static EstadoReserva desde(String nombre) {
        Supplier<EstadoReserva> fabrica = ESTADOS.get(nombre);
        if (fabrica == null) {
            throw new IllegalArgumentException("Estado desconocido: " + nombre);
        }
        return fabrica.get();
    }
}