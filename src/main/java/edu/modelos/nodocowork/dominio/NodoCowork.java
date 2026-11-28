package edu.modelos.nodocowork.dominio;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.function.UnaryOperator;

// FACADE: la unica puerta de entrada al dominio. El controlador solo conoce esta clase;
// no sabe de disponibilidad, tarifas, servicios, pasarela, almacenamiento ni avisos.
// Los metodos que cambian datos son synchronized: Spring atiende peticiones en paralelo y
// "revisar choque + guardar" debe ocurrir sin que otra peticion se cuele en medio.
public class NodoCowork {

    private final CatalogoEspacios espacios;
    private final RepositorioReservas reservas;                               // puerto (memoria o base de datos)
    private final Horario horario;
    private final Map<String, Tarifa> tarifas;                                // Strategy por tipo de cliente
    private final Map<String, UnaryOperator<Cotizacion>> servicios;           // Decorator por nombre
    private final PasarelaPago pasarela;                                      // Adapter
    private final List<ObservadorReserva> observadores = new ArrayList<>();   // Observer

    public NodoCowork(CatalogoEspacios espacios, RepositorioReservas reservas, Horario horario,
                      Map<String, Tarifa> tarifas, Map<String, UnaryOperator<Cotizacion>> servicios,
                      PasarelaPago pasarela) {
        this.espacios = espacios;
        this.reservas = reservas;
        this.horario = horario;
        this.tarifas = tarifas;
        this.servicios = servicios;
        this.pasarela = pasarela;
    }

    public void suscribir(ObservadorReserva observador) {
        observadores.add(observador);
    }

    // ---------- F1: espacios y disponibilidad ----------
    public List<Espacio> espacios() {
        return espacios.listar();
    }

    public boolean disponible(String espacioId, Franja franja) {
        Espacio espacio = espacios.obtener(espacioId);
        return horario.permite(franja) && !reservas.hayChoque(espacio.id(), franja);
    }

    // ---------- F2: crear reserva ----------
    public synchronized Reserva reservar(SolicitudReserva s) {
        Espacio espacio = espacios.obtener(s.espacioId());
        Tarifa tarifa = tarifas.get(s.tipoCliente());
        if (tarifa == null) {
            throw new IllegalArgumentException("Tipo de cliente no existe: " + s.tipoCliente());
        }
        horario.validar(s.franja());
        espacio.validarUso(s.asistentes(), s.franja());

        // Decorator: cada servicio envuelve a la cotizacion anterior
        Cotizacion cotizacion = new CotizacionBase(espacio, s.franja(), tarifa);
        Set<String> usados = new HashSet<>();
        for (String nombre : s.servicios()) {
            UnaryOperator<Cotizacion> servicio = servicios.get(nombre);
            if (servicio == null) {
                throw new IllegalArgumentException("Servicio no existe: " + nombre);
            }
            if (!usados.add(nombre)) {
                throw new IllegalArgumentException("Servicio repetido: " + nombre);
            }
            cotizacion = servicio.apply(cotizacion);
        }

        // Builder: arma la reserva (valida lo obligatorio) antes de revisar el choque
        Reserva reserva = new ReservaBuilder()
                .espacio(espacio)
                .franja(s.franja())
                .asistentes(s.asistentes())
                .cliente(s.cliente())
                .tipoCliente(s.tipoCliente())
                .servicios(s.servicios())
                .notas(s.notas())
                .cotizacion(cotizacion)
                .build();

        if (reservas.hayChoque(espacio.id(), s.franja())) {
            throw new ConflictoException("El espacio " + espacio.id() + " ya esta reservado en esa franja");
        }
        reservas.guardar(reserva);                    // el almacen le asigna el id
        notificar(EventoReserva.CREADA, reserva);
        return reserva;
    }

    // ---------- F3: consultar ----------
    public Reserva reserva(int id) {
        return reservas.obtener(id);
    }

    public List<Reserva> reservas() {
        return reservas.todas();
    }

    // ---------- F4: confirmar y cancelar ----------
    public synchronized Reserva confirmar(int id) {
        Reserva reserva = reservas.obtener(id);
        reserva.confirmar();
        reservas.guardar(reserva);
        notificar(EventoReserva.CONFIRMADA, reserva);
        return reserva;
    }

    public synchronized Reserva cancelar(int id) {
        Reserva reserva = reservas.obtener(id);
        reserva.cancelar();
        reservas.guardar(reserva);
        notificar(EventoReserva.CANCELADA, reserva);
        return reserva;
    }

    // ---------- F5: pagar ----------
    public synchronized ResultadoPago pagar(int id, String tarjeta) {
        if (tarjeta == null || tarjeta.isBlank()) {
            throw new IllegalArgumentException("La tarjeta es obligatoria");
        }
        Reserva reserva = reservas.obtener(id);
        reserva.validarPago();                                   // 409 si el estado no lo permite
        ResultadoPago resultado = pasarela.cobrar("RES-" + id, reserva.precio(), tarjeta);
        if (!resultado.aprobado()) {
            throw new PagoRechazadoException("Pago rechazado: " + resultado.mensaje());
        }
        reserva.pagar();
        reservas.guardar(reserva);
        notificar(EventoReserva.PAGADA, reserva);
        return resultado;
    }

    private void notificar(EventoReserva evento, Reserva reserva) {
        for (ObservadorReserva observador : observadores) {
            observador.alOcurrir(evento, reserva);
        }
    }
}