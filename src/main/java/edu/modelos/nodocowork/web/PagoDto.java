package edu.modelos.nodocowork.web;

// LO QUE SALE tras un pago aprobado.
public record PagoDto(int reservaId, String transaccion, int monto, String estado) { }