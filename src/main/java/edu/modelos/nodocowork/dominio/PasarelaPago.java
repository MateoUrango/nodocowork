package edu.modelos.nodocowork.dominio;

// INTERFAZ OBJETIVO del Adapter: asi queremos cobrar nosotros.
public interface PasarelaPago {
    ResultadoPago cobrar(String referencia, int monto, String tarjeta);
}