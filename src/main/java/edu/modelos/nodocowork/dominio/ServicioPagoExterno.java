package edu.modelos.nodocowork.dominio;

import java.util.concurrent.atomic.AtomicInteger;

// ADAPTADO: simula la libreria de un tercero. NO se modifica: su formato es el que es
// (monto en centavos, moneda, codigos de respuesta). Rechaza las tarjetas que terminan en 0000.
public class ServicioPagoExterno {

    public record RespuestaExterna(String codigo, String idTx, String detalle) { }

    private final AtomicInteger consecutivo = new AtomicInteger(1000);

    public RespuestaExterna procesar(String ordenRef, long montoCentavos, String moneda, String pan) {
        System.out.println("[PasarelaExterna] Orden " + ordenRef + " por " + montoCentavos + " centavos " + moneda);
        if (pan.endsWith("0000")) {
            return new RespuestaExterna("51", null, "FONDOS INSUFICIENTES");
        }
        return new RespuestaExterna("00", "TX-" + consecutivo.incrementAndGet(), "APROBADO");
    }
}