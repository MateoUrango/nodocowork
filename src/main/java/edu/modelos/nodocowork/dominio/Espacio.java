package edu.modelos.nodocowork.dominio;

// PRODUCTO del Factory Method. Cada tipo de espacio define su capacidad, su precio por hora
// y sus horas minimas. Las reglas comunes de uso viven aqui, una sola vez.
public abstract class Espacio {

    private final String id;
    private final String nombre;

    protected Espacio(String id, String nombre) {
        this.id = id;
        this.nombre = nombre;
    }

    public abstract String tipo();

    public abstract int capacidad();

    public abstract int precioHora();

    // Por defecto se puede reservar desde 1 hora; el auditorio lo sobreescribe.
    public int horasMinimas() {
        return 1;
    }

    public void validarUso(int asistentes, Franja franja) {
        if (asistentes < 1) {
            throw new IllegalArgumentException("Debe haber al menos 1 asistente");
        }
        if (asistentes > capacidad()) {
            throw new IllegalArgumentException("Capacidad excedida: " + tipo() + " admite maximo " + capacidad() + " personas");
        }
        if (franja.horas() < horasMinimas()) {
            throw new IllegalArgumentException(tipo() + " se reserva minimo por " + horasMinimas() + " hora(s)");
        }
    }

    public String id() {
        return id;
    }

    public String nombre() {
        return nombre;
    }
}