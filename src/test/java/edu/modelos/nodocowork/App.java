package edu.modelos.nodocowork;

import edu.modelos.nodocowork.dominio.*;
import java.time.DayOfWeek;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.function.UnaryOperator;

// Prueba del dominio en CONSOLA (sin Spring). Reproduce los escenarios principales.
// Para ejecutarla: boton "Run" sobre el main (VS Code) o desde el IDE.
public class App {

    static final LocalDate LUNES = LocalDate.of(2026, 12, 7);
    static final LocalDate DOMINGO = LocalDate.of(2026, 12, 6);

    // Ensamblaje a mano (lo mismo que hace NodoCoworkConfig en Spring). Los tests tambien lo usan.
    public static NodoCowork armar(ResumenReservas resumen) {
        CatalogoEspacios catalogo = new CatalogoEspacios(Map.of(
                "escritorio", new FabricaEscritorio(),
                "sala", new FabricaSala(),
                "auditorio", new FabricaAuditorio()));
        catalogo.agregar("escritorio", "E-01", "Escritorio 1");
        catalogo.agregar("escritorio", "E-02", "Escritorio 2");
        catalogo.agregar("sala", "S-01", "Sala Aurora");
        catalogo.agregar("auditorio", "A-01", "Auditorio Principal");

        Map<String, Tarifa> tarifas = Map.of(
                "ocasional", new TarifaPorHora(),
                "miembro", new TarifaMembresia(),
                "empresa", new TarifaPorDia());
        Map<String, UnaryOperator<Cotizacion>> servicios = Map.of(
                "proyector", Proyector::new,
                "cafe", ServicioCafe::new,
                "grabacion", Grabacion::new,
                "tecnico", TecnicoApoyo::new);

        NodoCowork nodo = new NodoCowork(catalogo, new RepositorioReservasMemoria(), new Horario(7, 20, Set.of(DayOfWeek.SUNDAY)),
                tarifas, servicios, new AdaptadorPasarela(new ServicioPagoExterno()));
        nodo.suscribir(resumen);
        nodo.suscribir(new CorreoSimulado());
        return nodo;
    }

    static SolicitudReserva pedir(String espacio, LocalDate fecha, int ini, int fin, int asistentes,
                                  String tipo, List<String> servicios) {
        return new SolicitudReserva(espacio, new Franja(fecha, ini, fin), asistentes, "Ana", tipo, servicios, "");
    }

    static void intentar(String titulo, Runnable accion) {
        System.out.println("\n== " + titulo);
        try {
            accion.run();
        } catch (RuntimeException e) {
            System.out.println("   ERROR (" + e.getClass().getSimpleName() + "): " + e.getMessage());
        }
    }

    public static void main(String[] args) {
        ResumenReservas resumen = new ResumenReservas(new RegistroEventosMemoria());
        NodoCowork nodo = armar(resumen);

        intentar("1. Reserva exitosa con servicios (sala 3 h + proyector + cafe)", () -> {
            Reserva r = nodo.reservar(pedir("S-01", LUNES, 9, 12, 6, "ocasional", List.of("proyector", "cafe")));
            System.out.println("   #" + r.id() + " " + r.descripcion() + " -> $" + r.precio() + " [" + r.estado() + "]");
        });
        intentar("2. Misma sala y franja de un miembro (esperado: 409 por solapamiento)", () ->
                nodo.reservar(pedir("S-01", LUNES, 10, 11, 2, "miembro", List.of())));
        intentar("3. Capacidad excedida (escritorio con 2 personas)", () ->
                nodo.reservar(pedir("E-01", LUNES, 9, 10, 2, "ocasional", List.of())));
        intentar("4. Fuera de horario (a las 21)", () ->
                nodo.reservar(pedir("E-01", LUNES, 19, 21, 1, "ocasional", List.of())));
        intentar("5. Domingo cerrado", () ->
                nodo.reservar(pedir("E-01", DOMINGO, 9, 10, 1, "ocasional", List.of())));
        intentar("6. Auditorio por 1 hora (minimo 2)", () ->
                nodo.reservar(pedir("A-01", LUNES, 9, 10, 50, "ocasional", List.of())));
        intentar("7. Servicio inexistente", () ->
                nodo.reservar(pedir("E-02", LUNES, 9, 10, 1, "ocasional", List.of("masaje"))));
        intentar("8. Miembro en escritorio 4 h (-25%) y empresa en auditorio 8 h (tope 6 h)", () -> {
            Reserva a = nodo.reservar(pedir("E-02", LUNES, 8, 12, 1, "miembro", List.of()));
            Reserva b = nodo.reservar(pedir("A-01", LUNES, 8, 16, 80, "empresa", List.of("grabacion", "tecnico")));
            System.out.println("   #" + a.id() + " -> $" + a.precio() + " | #" + b.id() + " -> $" + b.precio());
        });
        intentar("9. Pagar sin confirmar (409)", () -> nodo.pagar(1, "4111111111111111"));
        intentar("10. Confirmar y pagar con tarjeta rechazada (402) -> sigue confirmada", () -> {
            nodo.confirmar(1);
            try {
                nodo.pagar(1, "4111111111110000");
            } finally {
                System.out.println("   estado: " + nodo.reserva(1).estado());
            }
        });
        intentar("11. Pagar con tarjeta buena -> finalizada", () -> {
            ResultadoPago p = nodo.pagar(1, "4111111111111111");
            System.out.println("   transaccion " + p.transaccion() + " | estado: " + nodo.reserva(1).estado());
        });
        intentar("12. Cancelar una finalizada (409)", () -> nodo.cancelar(1));
        intentar("13. Cancelar la #2 y volver a reservar su franja", () -> {
            nodo.cancelar(2);
            Reserva r = nodo.reservar(pedir("E-02", LUNES, 8, 9, 1, "ocasional", List.of()));
            System.out.println("   nueva reserva #" + r.id() + " [" + r.estado() + "]");
        });
        intentar("14. Confirmar una cancelada (409)", () -> nodo.confirmar(2));
        intentar("15. Reserva inexistente (404)", () -> nodo.reserva(99));

        System.out.println("\n== Resumen: creadas=" + resumen.creadas() + " confirmadas=" + resumen.confirmadas()
                + " canceladas=" + resumen.canceladas() + " pagadas=" + resumen.pagadas() + " ingresos=$" + resumen.ingresos());
    }
}