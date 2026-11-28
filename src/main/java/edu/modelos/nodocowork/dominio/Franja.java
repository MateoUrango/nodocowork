package edu.modelos.nodocowork.dominio;

import java.time.LocalDate;

// Una fecha y un rango de horas enteras (por ejemplo 9 a 12). Es inmutable.
public record Franja(LocalDate fecha, int horaInicio, int horaFin) {

    public Franja {
        if (fecha == null) {
            throw new IllegalArgumentException("La fecha es obligatoria");
        }
        if (horaInicio < 0 || horaFin > 24 || horaInicio >= horaFin) {
            throw new IllegalArgumentException("Franja invalida: horaInicio debe ser menor que horaFin (entre 0 y 24)");
        }
    }

    public int horas() {
        return horaFin - horaInicio;
    }

    public boolean seSolapaCon(Franja otra) {
        return fecha.equals(otra.fecha) && horaInicio < otra.horaFin && otra.horaInicio < horaFin;
    }
}