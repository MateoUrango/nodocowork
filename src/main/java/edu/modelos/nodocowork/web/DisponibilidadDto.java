package edu.modelos.nodocowork.web;

// JSON de GET /api/espacios/{id}/disponibilidad
public record DisponibilidadDto(String espacioId, String fecha, int horaInicio, int horaFin, boolean disponible) { }
