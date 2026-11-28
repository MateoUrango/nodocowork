package edu.modelos.nodocowork.dominio;

// Se lanza cuando la peticion es valida pero choca con el estado actual (solapamiento,
// transicion de estado no permitida). La capa web la traduce a 409.
public class ConflictoException extends RuntimeException {
    public ConflictoException(String mensaje) {
        super(mensaje);
    }
}