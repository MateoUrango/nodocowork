package edu.modelos.nodocowork;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import edu.modelos.nodocowork.dominio.Franja;
import edu.modelos.nodocowork.dominio.NodoCowork;
import edu.modelos.nodocowork.dominio.RepositorioReservas;
import edu.modelos.nodocowork.dominio.Reserva;
import edu.modelos.nodocowork.dominio.ResumenReservas;
import java.time.LocalDate;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

// Prueba de integracion: levanta Spring con la base H2 de src/test/resources y comprueba
// que las reservas y el resumen realmente se guardan y se leen de la base de datos.
@SpringBootTest
class PersistenciaTest {

    @Autowired
    NodoCowork nodo;

    @Autowired
    RepositorioReservas repositorio;

    @Autowired
    ResumenReservas resumen;

    @Test
    void laReservaYSuEstadoSeGuardanEnLaBaseDeDatos() {
        LocalDate lunes = LocalDate.of(2031, 3, 3);
        int creadasAntes = resumen.creadas();

        Reserva creada = nodo.reservar(App.pedir("S-02", lunes, 9, 11, 4, "ocasional", List.of("proyector")));
        assertTrue(creada.id() > 0);                                   // el id lo genero la base de datos

        Reserva leida = repositorio.obtener(creada.id());              // se lee de nuevo desde la tabla
        assertEquals("pendiente", leida.estado());
        assertEquals(creada.precio(), leida.precio());
        assertEquals(List.of("proyector"), leida.servicios());

        nodo.confirmar(creada.id());
        assertEquals("confirmada", repositorio.obtener(creada.id()).estado());   // el cambio de estado quedo guardado
        assertTrue(repositorio.hayChoque("S-02", new Franja(lunes, 10, 12)));    // el choque se calcula con lo guardado
        assertEquals(creadasAntes + 1, resumen.creadas());             // el resumen sale de la tabla de eventos
    }
}