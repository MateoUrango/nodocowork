package edu.modelos.nodocowork.config;

import edu.modelos.nodocowork.dominio.*;
import java.time.DayOfWeek;
import java.util.Map;
import java.util.Set;
import java.util.function.UnaryOperator;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

// ENSAMBLAJE: crea y conecta los objetos del dominio (lo que hacia App.java en la consola)
// y carga los datos de ejemplo. El dominio no sabe que existe Spring ni la base de datos:
// RepositorioReservas y RegistroEventos llegan ya implementados (versiones JPA/PostgreSQL).
//
// Para el "cambio en vivo":
//   - Nueva tarifa (por ejemplo estudiante): una clase TarifaEstudiante + una linea en el mapa de tarifas.
//   - Nuevo servicio (por ejemplo impresion): una clase Impresion + una linea en el mapa de servicios.
//   - Nuevo tipo de espacio: una clase + su fabrica + una linea en el mapa de fabricas.
@Configuration //define beans
public class NodoCoworkConfig {

    // Horario leido de application.properties (por defecto 7 a 20). Los domingos se cierra.
    @Bean
    public Horario horario(@Value("${nodocowork.horario.apertura:7}") int apertura,
                           @Value("${nodocowork.horario.cierre:20}") int cierre) {
        return new Horario(apertura, cierre, Set.of(DayOfWeek.SUNDAY));
    }

    // Datos de ejemplo: 5 espacios de 3 tipos distintos (los espacios viven en el codigo;
    // las reservas y los eventos si se guardan en la base de datos).
    @Bean
    public CatalogoEspacios catalogoEspacios() {
        CatalogoEspacios catalogo = new CatalogoEspacios(Map.of(
                "escritorio", new FabricaEscritorio(),
                "sala", new FabricaSala(),
                "auditorio", new FabricaAuditorio()));
        catalogo.agregar("escritorio", "E-01", "Escritorio compartido 1");
        catalogo.agregar("escritorio", "E-02", "Escritorio compartido 2");
        catalogo.agregar("sala", "S-01", "Sala Aurora");
        catalogo.agregar("sala", "S-02", "Sala Orion");
        catalogo.agregar("auditorio", "A-01", "Auditorio Principal");
        return catalogo;
    }

    // Pasarela externa (simulada) envuelta por el Adapter.
    @Bean
    public PasarelaPago pasarelaPago() {
        return new AdaptadorPasarela(new ServicioPagoExterno());
    }

    // Observadores: son beans para poder COMPARTIRSE con el controlador.
    // El resumen anota los eventos en la base de datos (RegistroEventos).
    @Bean
    public ResumenReservas resumenReservas(RegistroEventos registro) {
        return new ResumenReservas(registro);
    }

    @Bean
    public CorreoSimulado correoSimulado() {
        return new CorreoSimulado();
    }

    @Bean
    public NodoCowork nodoCowork(CatalogoEspacios catalogo, RepositorioReservas reservas, Horario horario,
                                 PasarelaPago pasarela, ResumenReservas resumen, CorreoSimulado correo) {
        Map<String, Tarifa> tarifas = Map.of(
                "ocasional", new TarifaPorHora(),
                "miembro", new TarifaMembresia(),
                "empresa", new TarifaPorDia());

        Map<String, UnaryOperator<Cotizacion>> servicios = Map.of(
                "proyector", Proyector::new,
                "cafe", ServicioCafe::new,
                "grabacion", Grabacion::new,
                "tecnico", TecnicoApoyo::new);

        NodoCowork nodo = new NodoCowork(catalogo, reservas, horario, tarifas, servicios, pasarela);
        nodo.suscribir(resumen);    // Observer 1
        nodo.suscribir(correo);     // Observer 2
        return nodo;
    }
}