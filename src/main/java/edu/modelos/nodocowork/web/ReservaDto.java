package edu.modelos.nodocowork.web;

import edu.modelos.nodocowork.dominio.Reserva;
import java.util.List;

// LO QUE SALE: una reserva como JSON (contrato publico con los clientes).
public record ReservaDto(int id, String espacioId, String espacio, String fecha, int horaInicio, int horaFin,
                         int asistentes, String cliente, String tipoCliente, List<String> servicios,
                         String notas, String descripcion, int precio, String estado) {

    public static ReservaDto desde(Reserva r) {
        return new ReservaDto(r.id(), r.espacio().id(), r.espacio().nombre(), r.franja().fecha().toString(),
                r.franja().horaInicio(), r.franja().horaFin(), r.asistentes(), r.cliente(), r.tipoCliente(),
                r.servicios(), r.notas(), r.descripcion(), r.precio(), r.estado());
    }
}