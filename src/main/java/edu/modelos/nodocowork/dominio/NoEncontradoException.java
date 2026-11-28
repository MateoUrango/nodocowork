package edu.modelos.nodocowork.dominio;

// Se lanza cuando se pide algo que no existe (espacio o reserva). La capa web la traduce a 404.
public class NoEncontradoException extends RuntimeException {
    public NoEncontradoException(String mensaje) {
        super(mensaje);
    }
}