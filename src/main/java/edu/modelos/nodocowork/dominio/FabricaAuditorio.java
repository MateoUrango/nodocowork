package edu.modelos.nodocowork.dominio;

public class FabricaAuditorio extends FabricaEspacio {
    @Override protected Espacio crearEspacio(String id, String nombre) { return new Auditorio(id, nombre); }
}