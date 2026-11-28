package edu.modelos.nodocowork.dominio;

import java.time.DayOfWeek;
import java.util.Set;

// Horario de atencion de NodoCowork. Se recibe por el constructor (lo crea la configuracion),
// asi no hace falta un Singleton: hay un solo objeto porque solo se crea una vez.
public class Horario {

    private final int apertura;
    private final int cierre;
    private final Set<DayOfWeek> diasCerrados;

    public Horario(int apertura, int cierre, Set<DayOfWeek> diasCerrados) {
        this.apertura = apertura;
        this.cierre = cierre;
        this.diasCerrados = diasCerrados;
    }

    public boolean permite(Franja franja) {
        return !diasCerrados.contains(franja.fecha().getDayOfWeek())
                && franja.horaInicio() >= apertura
                && franja.horaFin() <= cierre;
    }

    public void validar(Franja franja) {
        if (!permite(franja)) {
            throw new IllegalArgumentException("Fuera del horario de atencion (" + descripcion() + ")");
        }
    }

    public String descripcion() {
        return apertura + ":00 a " + cierre + ":00, dias cerrados: " + diasCerrados;
    }
}