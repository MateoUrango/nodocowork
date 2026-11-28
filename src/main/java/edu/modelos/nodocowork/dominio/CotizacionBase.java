package edu.modelos.nodocowork.dominio;

// Componente concreto: el espacio por la franja, con la tarifa (Strategy) que corresponde.
public class CotizacionBase implements Cotizacion {

    private final Espacio espacio;
    private final Franja franja;
    private final Tarifa tarifa;

    public CotizacionBase(Espacio espacio, Franja franja, Tarifa tarifa) {
        this.espacio = espacio;
        this.franja = franja;
        this.tarifa = tarifa;
    }

    @Override public String descripcion() {
        return espacio.tipo() + " '" + espacio.nombre() + "', " + franja.horas() + " h, tarifa " + tarifa.nombre();
    }

    @Override public int precio() {
        return tarifa.calcular(espacio, franja);
    }
}