package edu.modelos.nodocowork.dominio;

import java.util.List;

// OBSERVER que alimenta GET /api/resumen: cada aviso de una reserva se anota en el
// RegistroEventos, y el resumen se calcula a partir de lo anotado.
// Es un bean compartido: el mismo objeto que se suscribe a NodoCowork lo lee el controlador.
public class ResumenReservas implements ObservadorReserva {

    private final RegistroEventos registro;

    public ResumenReservas(RegistroEventos registro) {
        this.registro = registro;
    }

    @Override
    public void alOcurrir(EventoReserva evento, Reserva reserva) {
        registro.registrar(evento, reserva.id(), reserva.precio());
    }

    public int creadas() { return registro.contar(EventoReserva.CREADA); }
    public int confirmadas() { return registro.contar(EventoReserva.CONFIRMADA); }
    public int canceladas() { return registro.contar(EventoReserva.CANCELADA); }
    public int pagadas() { return registro.contar(EventoReserva.PAGADA); }
    public int ingresos() { return registro.totalMonto(EventoReserva.PAGADA); }
}