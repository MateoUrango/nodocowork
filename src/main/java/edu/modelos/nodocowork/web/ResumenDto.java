package edu.modelos.nodocowork.web;

import edu.modelos.nodocowork.dominio.ResumenReservas;

// JSON de GET /api/resumen
public record ResumenDto(int creadas, int confirmadas, int canceladas, int pagadas, int ingresos) {

    public static ResumenDto desde(ResumenReservas r) {
        return new ResumenDto(r.creadas(), r.confirmadas(), r.canceladas(), r.pagadas(), r.ingresos());
    }
}