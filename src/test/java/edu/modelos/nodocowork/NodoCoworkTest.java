package edu.modelos.nodocowork;

import static edu.modelos.nodocowork.App.DOMINGO;
import static edu.modelos.nodocowork.App.LUNES;
import static edu.modelos.nodocowork.App.pedir;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import edu.modelos.nodocowork.dominio.*;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

// Pruebas del dominio: no necesitan Spring ni base de datos (usan el almacenamiento en memoria).
class NodoCoworkTest {

    private ResumenReservas resumen;
    private NodoCowork nodo;

    @BeforeEach
    void preparar() {
        resumen = new ResumenReservas(new RegistroEventosMemoria());
        nodo = App.armar(resumen);
    }

    @Test
    void reservaConServiciosCalculaElPrecio() {
        Reserva r = nodo.reservar(pedir("S-01", LUNES, 9, 12, 6, "ocasional", List.of("proyector", "cafe")));
        assertEquals(155000, r.precio());          // 3 h * 40000 + 15000 + 20000
        assertEquals("pendiente", r.estado());
        assertEquals(1, r.id());                   // el almacen asigno el id
    }

    @Test
    void cadaTipoDeClienteUsaSuTarifa() {
        assertEquals(24000, nodo.reservar(pedir("E-01", LUNES, 8, 12, 1, "miembro", List.of())).precio());
        assertEquals(900000, nodo.reservar(pedir("A-01", LUNES, 8, 16, 80, "empresa", List.of())).precio());
    }

    @Test
    void rechazaCapacidadExcedidaHorarioYMinimoDelAuditorio() {
        assertThrows(IllegalArgumentException.class,
                () -> nodo.reservar(pedir("E-01", LUNES, 9, 10, 2, "ocasional", List.of())));
        assertThrows(IllegalArgumentException.class,
                () -> nodo.reservar(pedir("E-01", LUNES, 19, 21, 1, "ocasional", List.of())));
        assertThrows(IllegalArgumentException.class,
                () -> nodo.reservar(pedir("E-01", DOMINGO, 9, 10, 1, "ocasional", List.of())));
        assertThrows(IllegalArgumentException.class,
                () -> nodo.reservar(pedir("A-01", LUNES, 9, 10, 50, "ocasional", List.of())));
    }

    @Test
    void rechazaServicioOTipoDeClienteInexistente() {
        assertThrows(IllegalArgumentException.class,
                () -> nodo.reservar(pedir("E-01", LUNES, 9, 10, 1, "ocasional", List.of("masaje"))));
        assertThrows(IllegalArgumentException.class,
                () -> nodo.reservar(pedir("E-01", LUNES, 9, 10, 1, "vip", List.of())));
    }

    @Test
    void noPermiteSolaparseYCancelarLiberaElEspacio() {
        Reserva primera = nodo.reservar(pedir("S-01", LUNES, 9, 12, 4, "ocasional", List.of()));
        assertThrows(ConflictoException.class,
                () -> nodo.reservar(pedir("S-01", LUNES, 11, 13, 4, "ocasional", List.of())));
        nodo.cancelar(primera.id());
        assertTrue(nodo.disponible("S-01", primera.franja()));
        nodo.reservar(pedir("S-01", LUNES, 11, 13, 4, "ocasional", List.of()));   // ahora si
    }

    @Test
    void disponibilidadRefleja() {
        Franja franja = new Franja(LUNES, 9, 10);
        assertTrue(nodo.disponible("E-01", franja));
        nodo.reservar(pedir("E-01", LUNES, 9, 10, 1, "ocasional", List.of()));
        assertFalse(nodo.disponible("E-01", franja));
        assertThrows(NoEncontradoException.class, () -> nodo.disponible("X-99", franja));
    }

    @Test
    void soloSePermitenLasTransicionesValidas() {
        Reserva r = nodo.reservar(pedir("E-01", LUNES, 9, 10, 1, "ocasional", List.of()));
        assertThrows(ConflictoException.class, () -> nodo.pagar(r.id(), "4111111111111111"));  // sin confirmar
        nodo.confirmar(r.id());
        assertThrows(ConflictoException.class, () -> nodo.confirmar(r.id()));                  // ya confirmada
        nodo.pagar(r.id(), "4111111111111111");
        assertEquals("finalizada", nodo.reserva(r.id()).estado());
        assertThrows(ConflictoException.class, () -> nodo.cancelar(r.id()));
        assertThrows(ConflictoException.class, () -> nodo.pagar(r.id(), "4111111111111111"));  // no se paga dos veces
    }

    @Test
    void unaReservaCanceladaNoSePuedeConfirmarNiPagar() {
        Reserva r = nodo.reservar(pedir("E-01", LUNES, 9, 10, 1, "ocasional", List.of()));
        nodo.cancelar(r.id());
        assertThrows(ConflictoException.class, () -> nodo.confirmar(r.id()));
        assertThrows(ConflictoException.class, () -> nodo.pagar(r.id(), "4111111111111111"));
    }

    @Test
    void pagoRechazadoNoCambiaElEstadoNiElResumen() {
        Reserva r = nodo.reservar(pedir("E-01", LUNES, 9, 10, 1, "ocasional", List.of()));
        nodo.confirmar(r.id());
        assertThrows(PagoRechazadoException.class, () -> nodo.pagar(r.id(), "4111111111110000"));
        assertEquals("confirmada", nodo.reserva(r.id()).estado());
        assertEquals(0, resumen.pagadas());
    }

    @Test
    void elResumenSeAlimentaConLosAvisos() {
        Reserva a = nodo.reservar(pedir("E-01", LUNES, 9, 10, 1, "ocasional", List.of()));   // 8000
        Reserva b = nodo.reservar(pedir("E-02", LUNES, 9, 10, 1, "ocasional", List.of()));
        nodo.confirmar(a.id());
        nodo.pagar(a.id(), "4111111111111111");
        nodo.cancelar(b.id());
        assertEquals(2, resumen.creadas());
        assertEquals(1, resumen.confirmadas());
        assertEquals(1, resumen.canceladas());
        assertEquals(1, resumen.pagadas());
        assertEquals(8000, resumen.ingresos());
    }

    @Test
    void reservaInexistente() {
        assertThrows(NoEncontradoException.class, () -> nodo.reserva(99));
    }

    // La base de datos guarda el estado como texto: debe poder reconstruirse la reserva.
    @Test
    void unaReservaReconstruidaDesdeElAlmacenConservaSuEstado() {
        Reserva r = new ReservaBuilder()
                .id(7).espacio(new Escritorio("E-01", "Escritorio 1")).franja(new Franja(LUNES, 9, 10))
                .asistentes(1).cliente("Ana").descripcion("Escritorio 1 h").precio(8000)
                .estado("confirmada").build();
        assertEquals("confirmada", r.estado());
        r.pagar();
        assertEquals("finalizada", r.estado());
        assertThrows(IllegalArgumentException.class, () -> EstadosReserva.desde("rara"));
    }
}