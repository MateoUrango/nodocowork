package edu.modelos.nodocowork.dominio;

import java.util.List;

// La reserva. Se crea SOLO con ReservaBuilder (constructor de paquete).
// El estado es un objeto State que la reserva crea y guarda (composicion).
// El id vale 0 hasta que el repositorio la guarda por primera vez y se lo asigna.
public class Reserva {

    private int id;
    private final Espacio espacio;
    private final Franja franja;
    private final int asistentes;
    private final String cliente;
    private final String tipoCliente;
    private final List<String> servicios;
    private final String notas;
    private final String descripcion;
    private final int precio;
    private EstadoReserva estado;

    Reserva(ReservaBuilder b) {
        this.id = b.id;
        this.espacio = b.espacio;
        this.franja = b.franja;
        this.asistentes = b.asistentes;
        this.cliente = b.cliente;
        this.tipoCliente = b.tipoCliente;
        this.servicios = List.copyOf(b.servicios);
        this.notas = b.notas;
        this.descripcion = b.descripcion;
        this.precio = b.precio;
        // Una reserva nueva nace pendiente; una cargada de la base de datos recupera su estado.
        this.estado = (b.estado == null) ? new EstadoPendiente() : EstadosReserva.desde(b.estado);
    }

    // Lo llama el repositorio al guardar por primera vez.
    public void asignarId(int id) {
        if (this.id != 0) {
            throw new IllegalStateException("La reserva ya tiene id");
        }
        this.id = id;
    }

    // Las transiciones se delegan al estado actual (State).
    public void confirmar() { estado = estado.confirmar(); }

    public void cancelar() { estado = estado.cancelar(); }

    public void pagar() { estado = estado.pagar(); }

    // Comprueba que el pago es posible SIN cambiar el estado (lanza ConflictoException si no).
    // Se usa antes de llamar a la pasarela: no se cobra algo que luego no se puede registrar.
    public void validarPago() { estado.pagar(); }

    public boolean ocupaEspacio() { return estado.ocupaEspacio(); }

    public int id() { return id; }
    public Espacio espacio() { return espacio; }
    public Franja franja() { return franja; }
    public int asistentes() { return asistentes; }
    public String cliente() { return cliente; }
    public String tipoCliente() { return tipoCliente; }
    public List<String> servicios() { return servicios; }
    public String notas() { return notas; }
    public String descripcion() { return descripcion; }
    public int precio() { return precio; }
    public String estado() { return estado.nombre(); }
}