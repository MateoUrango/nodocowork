package edu.modelos.nodocowork.dominio;

// Se lanza cuando la pasarela externa rechaza el cobro. La capa web la traduce a 402.
public class PagoRechazadoException extends RuntimeException {
    public PagoRechazadoException(String mensaje) {
        super(mensaje);
    }
}