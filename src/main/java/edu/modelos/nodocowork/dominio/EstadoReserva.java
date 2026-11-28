package edu.modelos.nodocowork.dominio;

// STATE: cada estado sabe a cual estado se pasa (o si la accion no esta permitida).
// Por defecto TODA accion esta prohibida; cada estado concreto sobreescribe solo las que permite.
// Asi no hay if/switch de estados repartidos por el codigo.
public interface EstadoReserva {

    String nombre();

    // true si la reserva sigue ocupando el espacio (las canceladas lo liberan)
    boolean ocupaEspacio();

    default EstadoReserva confirmar() {
        throw rechazar("confirmar");
    }

    default EstadoReserva cancelar() {
        throw rechazar("cancelar");
    }

    default EstadoReserva pagar() {
        throw rechazar("pagar");
    }

    private ConflictoException rechazar(String accion) {
        return new ConflictoException("No se puede " + accion + " una reserva " + nombre());
    }
}