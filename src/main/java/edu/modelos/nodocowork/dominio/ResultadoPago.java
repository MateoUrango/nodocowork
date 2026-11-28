package edu.modelos.nodocowork.dominio;

// Respuesta de pago en NUESTRO formato.
public record ResultadoPago(boolean aprobado, String transaccion, String mensaje) { }