package edu.modelos.nodocowork.dominio;

// Doble papel (como Bebida en la cafeteria): es el COMPONENTE del Decorator y lo que se
// consulta al final (descripcion y precio de la reserva).
public interface Cotizacion {
    String descripcion();

    int precio();
}