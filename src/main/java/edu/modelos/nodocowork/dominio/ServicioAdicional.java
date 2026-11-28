package edu.modelos.nodocowork.dominio;

// DECORATOR: envuelve otra Cotizacion y le suma su nombre y su costo.
// Se pueden apilar en cualquier combinacion.
public abstract class ServicioAdicional implements Cotizacion {

    protected final Cotizacion envuelta;

    protected ServicioAdicional(Cotizacion envuelta) {
        this.envuelta = envuelta;
    }

    protected abstract String nombre();

    protected abstract int costo();

    @Override public String descripcion() {
        return envuelta.descripcion() + " + " + nombre();
    }

    @Override public int precio() {
        return envuelta.precio() + costo();
    }
}