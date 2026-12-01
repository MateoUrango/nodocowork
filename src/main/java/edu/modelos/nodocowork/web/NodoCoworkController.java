package edu.modelos.nodocowork.web;

import edu.modelos.nodocowork.dominio.Franja;
import edu.modelos.nodocowork.dominio.NodoCowork;
import edu.modelos.nodocowork.dominio.Reserva;
import edu.modelos.nodocowork.dominio.ResultadoPago;
import edu.modelos.nodocowork.dominio.ResumenReservas;
import java.net.URI;
import java.time.LocalDate;
import java.util.List;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

// CONTROLADOR delgado: traduce HTTP a llamadas al Facade (NodoCowork) y el resultado a JSON.
// No tiene reglas de negocio.
@RestController
public class NodoCoworkController {

    private final NodoCowork nodo;
    private final ResumenReservas resumen;

    // Spring entrega los dos beans creados en NodoCoworkConfig.
    public NodoCoworkController(NodoCowork nodo, ResumenReservas resumen) {
        this.nodo = nodo;
        this.resumen = resumen;
    }

    // F1: listar espacios
    @GetMapping("/api/espacios")
    public List<EspacioDto> espacios() {
        return nodo.espacios().stream().map(EspacioDto::desde).toList();
    }

    // F1: disponibilidad de un espacio en una franja (parametros en la query / peticion xd)
    @GetMapping("/api/espacios/{id}/disponibilidad")
    public DisponibilidadDto disponibilidad(@PathVariable("id") String id,
                                            @RequestParam("fecha") @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate fecha,
                                            @RequestParam("horaInicio") int horaInicio,
                                            @RequestParam("horaFin") int horaFin) {
        boolean disponible = nodo.disponible(id, new Franja(fecha, horaInicio, horaFin));
        return new DisponibilidadDto(id, fecha.toString(), horaInicio, horaFin, disponible);
    }

    // F2: crear reserva -> 201 Created (mensajes de respuesta exitosa como norbey, tremendo exitoso)
    @PostMapping("/api/reservas")
    public ResponseEntity<ReservaDto> crear(@RequestBody ReservaSolicitud solicitud) {
        Reserva reserva = nodo.reservar(solicitud.aDominio());
        return ResponseEntity.created(URI.create("/api/reservas/" + reserva.id())).body(ReservaDto.desde(reserva));
    }

    // F3: listar todas las reservas guardadas
    @GetMapping("/api/reservas")
    public List<ReservaDto> listar() {
        return nodo.reservas().stream().map(ReservaDto::desde).toList();
    }

    // F3: consultar una reserva
    @GetMapping("/api/reservas/{id}")
    public ReservaDto consultar(@PathVariable("id") int id) {
        return ReservaDto.desde(nodo.reserva(id));
    }

    // F4: confirmar
    @PostMapping("/api/reservas/{id}/confirmar")
    public ReservaDto confirmar(@PathVariable("id") int id) {
        return ReservaDto.desde(nodo.confirmar(id));
    }

    // F4: cancelar
    @PostMapping("/api/reservas/{id}/cancelar")
    public ReservaDto cancelar(@PathVariable("id") int id) {
        return ReservaDto.desde(nodo.cancelar(id));
    }

    // F5: pagar con la pasarela externa (a traves del Adapter)
    @PostMapping("/api/reservas/{id}/pago")
    public PagoDto pagar(@PathVariable("id") int id, @RequestBody PagoSolicitud solicitud) {
        ResultadoPago pago = nodo.pagar(id, solicitud.tarjeta());
        Reserva reserva = nodo.reserva(id);
        return new PagoDto(id, pago.transaccion(), reserva.precio(), reserva.estado());
    }

    // F6: resumen alimentado por el Observer
    @GetMapping("/api/resumen")
    public ResumenDto resumen() {
        return ResumenDto.desde(resumen);
    }
}