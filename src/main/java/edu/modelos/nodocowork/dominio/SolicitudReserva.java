package edu.modelos.nodocowork.dominio;

import java.util.List;

// Los datos que el cliente pide para reservar, ya en tipos del dominio.
public record SolicitudReserva(String espacioId, Franja franja, int asistentes, String cliente,
                               String tipoCliente, List<String> servicios, String notas) { }