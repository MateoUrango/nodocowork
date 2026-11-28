package edu.modelos.nodocowork.web;

import edu.modelos.nodocowork.dominio.Franja;
import edu.modelos.nodocowork.dominio.SolicitudReserva;
import java.time.LocalDate;
import java.util.List;

// LO QUE LLEGA en POST /api/reservas. Ejemplo:
// {"espacioId":"S-01","fecha":"2026-12-07","horaInicio":9,"horaFin":12,"asistentes":6,
//  "cliente":"Ana","tipoCliente":"miembro","servicios":["proyector","cafe"],"notas":"Reunion"}
public record ReservaSolicitud(String espacioId, LocalDate fecha, int horaInicio, int horaFin, int asistentes,
                               String cliente, String tipoCliente, List<String> servicios, String notas) {

    // Valores por defecto para lo opcional.
    public ReservaSolicitud {
        if (servicios == null) {
            servicios = List.of();
        }
        if (tipoCliente == null || tipoCliente.isBlank()) {
            tipoCliente = "ocasional";
        }
    }

    // Traduce el JSON a los tipos del dominio.
    public SolicitudReserva aDominio() {
        return new SolicitudReserva(espacioId, new Franja(fecha, horaInicio, horaFin),
                asistentes, cliente, tipoCliente, servicios, notas);
    }
}