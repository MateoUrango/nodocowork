package edu.modelos.nodocowork.dominio;

public class FabricaSala extends FabricaEspacio {
    @Override protected Espacio crearEspacio(String id, String nombre) { return new SalaReuniones(id, nombre); }
}