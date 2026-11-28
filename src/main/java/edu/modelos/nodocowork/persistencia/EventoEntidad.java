package edu.modelos.nodocowork.persistencia;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

// Fila de la tabla "eventos_reserva": un aviso del Observer (CREADA, CONFIRMADA, ...).
// De esta tabla sale el resumen, asi no se pierde al reiniciar el servidor.
@Entity
@Table(name = "eventos_reserva")
public class EventoEntidad {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 20)
    private String tipo;

    @Column(nullable = false)
    private int reservaId;

    @Column(nullable = false)
    private int monto;

    protected EventoEntidad() { }   // lo exige JPA

    public EventoEntidad(String tipo, int reservaId, int monto) {
        this.tipo = tipo;
        this.reservaId = reservaId;
        this.monto = monto;
    }

    public Long getId() { return id; }
    public String getTipo() { return tipo; }
    public int getReservaId() { return reservaId; }
    public int getMonto() { return monto; }
}