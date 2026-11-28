package edu.modelos.nodocowork.web;

// LO QUE LLEGA en POST /api/reservas/{id}/pago. Ejemplo: {"tarjeta":"4111111111111111"}
// (la pasarela simulada rechaza las tarjetas que terminan en 0000)
public record PagoSolicitud(String tarjeta) { }