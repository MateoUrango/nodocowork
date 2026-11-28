package edu.modelos.nodocowork.dominio;

// ADAPTER: traduce nuestro cobrar(...) al formato del servicio externo y su respuesta al nuestro.
// Si cambiamos de proveedor de pagos, solo se reemplaza esta clase.
public class AdaptadorPasarela implements PasarelaPago {

    private final ServicioPagoExterno externo;

    public AdaptadorPasarela(ServicioPagoExterno externo) {
        this.externo = externo;
    }

    @Override
    public ResultadoPago cobrar(String referencia, int monto, String tarjeta) {
        ServicioPagoExterno.RespuestaExterna r = externo.procesar(referencia, monto * 100L, "COP", tarjeta);
        boolean aprobado = r.codigo().equals("00");
        return new ResultadoPago(aprobado, r.idTx(), r.detalle());
    }
}