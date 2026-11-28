package edu.modelos.nodocowork.dominio;

public class FabricaEscritorio extends FabricaEspacio {
    @Override protected Espacio crearEspacio(String id, String nombre) { return new Escritorio(id, nombre); }
}