package edu.modelos.nodocowork.dominio;

// CREADOR del Factory Method (igual que Barista en la cafeteria): el metodo abrir() es el
// "esqueleto" y crearEspacio() es el metodo fabrica que cada subclase implementa.
public abstract class FabricaEspacio {

    protected abstract Espacio crearEspacio(String id, String nombre);

    public Espacio abrir(String id, String nombre) {
        Espacio espacio = crearEspacio(id, nombre);
        System.out.println("[Fabrica] Nuevo espacio: " + espacio.tipo() + " '" + nombre + "' (" + id + ")");
        return espacio;
    }
}