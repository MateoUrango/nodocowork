package edu.modelos.nodocowork.dominio;

// Observador que "envia" un correo al cliente (solo lo imprime en consola).
public class CorreoSimulado implements ObservadorReserva {
    @Override
    public void alOcurrir(EventoReserva evento, Reserva reserva) {
        System.out.println("[Correo] Para " + reserva.cliente() + ": reserva #" + reserva.id()
                + " " + evento + " (" + reserva.espacio().nombre() + ", " + reserva.franja().fecha()
                + " de " + reserva.franja().horaInicio() + " a " + reserva.franja().horaFin() + ")");
    }
}