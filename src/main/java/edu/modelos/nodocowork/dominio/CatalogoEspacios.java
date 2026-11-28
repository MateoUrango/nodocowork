package edu.modelos.nodocowork.dominio;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

// Guarda los espacios y los crea con la fabrica que corresponde a cada tipo.
// Las fabricas se RECIBEN por el constructor (agregacion): agregar un tipo nuevo de espacio
// es crear su clase y su fabrica, y registrarla en la configuracion.
public class CatalogoEspacios {

    private final Map<String, FabricaEspacio> fabricas;
    private final Map<String, Espacio> espacios = new LinkedHashMap<>();

    public CatalogoEspacios(Map<String, FabricaEspacio> fabricas) {
        this.fabricas = fabricas;
    }

    public void agregar(String tipo, String id, String nombre) {
        FabricaEspacio fabrica = fabricas.get(tipo);
        if (fabrica == null) {
            throw new IllegalArgumentException("Tipo de espacio no existe: " + tipo);
        }
        if (espacios.containsKey(id)) {
            throw new IllegalArgumentException("Ya existe un espacio con id " + id);
        }
        espacios.put(id, fabrica.abrir(id, nombre));
    }

    public List<Espacio> listar() {
        return List.copyOf(espacios.values());
    }

    public Espacio obtener(String id) {
        if (id == null || id.isBlank()) {
            throw new IllegalArgumentException("espacioId es obligatorio");
        }
        Espacio espacio = espacios.get(id);
        if (espacio == null) {
            throw new NoEncontradoException("Espacio no existe: " + id);
        }
        return espacio;
    }
}