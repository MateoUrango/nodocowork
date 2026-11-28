package edu.modelos.nodocowork.persistencia;

import edu.modelos.nodocowork.dominio.CatalogoEspacios;
import edu.modelos.nodocowork.dominio.Franja;
import edu.modelos.nodocowork.dominio.NoEncontradoException;
import edu.modelos.nodocowork.dominio.Reserva;
import edu.modelos.nodocowork.dominio.ReservaBuilder;
import edu.modelos.nodocowork.dominio.RepositorioReservas;
import java.util.List;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Repository;

// ADAPTADOR de base de datos para el puerto RepositorioReservas del dominio.
// Traduce entre Reserva (dominio) y ReservaEntidad (tabla). Las reglas (si una reserva ocupa
// el espacio, si dos franjas se solapan) se siguen decidiendo en el dominio, no en el SQL.
@Repository
public class RepositorioReservasJpa implements RepositorioReservas {

    private final ReservaJpaRepository jpa;
    private final CatalogoEspacios espacios;    // para reconstruir el Espacio a partir de su id

    public RepositorioReservasJpa(ReservaJpaRepository jpa, CatalogoEspacios espacios) {
        this.jpa = jpa;
        this.espacios = espacios;
    }

    @Override
    public void guardar(Reserva reserva) {
        ReservaEntidad guardada = jpa.save(aEntidad(reserva));
        if (reserva.id() == 0) {
            reserva.asignarId(guardada.getId());    // el id lo genero la base de datos
        }
    }

    @Override
    public Reserva obtener(int id) {
        return jpa.findById(id)
                .map(this::aDominio)
                .orElseThrow(() -> new NoEncontradoException("Reserva no existe: " + id));
    }

    @Override
    public boolean hayChoque(String espacioId, Franja franja) {
        return jpa.findByEspacioIdAndFecha(espacioId, franja.fecha()).stream()
                .map(this::aDominio)
                .anyMatch(r -> r.ocupaEspacio() && r.franja().seSolapaCon(franja));
    }

    @Override
    public List<Reserva> todas() {
        return jpa.findAll(Sort.by("id")).stream().map(this::aDominio).toList();
    }

    // ---------- traduccion dominio <-> tabla ----------

    private ReservaEntidad aEntidad(Reserva r) {
        ReservaEntidad e = new ReservaEntidad();
        if (r.id() != 0) {
            e.setId(r.id());                        // con id existente, save() actualiza la fila
        }
        e.setEspacioId(r.espacio().id());
        e.setFecha(r.franja().fecha());
        e.setHoraInicio(r.franja().horaInicio());
        e.setHoraFin(r.franja().horaFin());
        e.setAsistentes(r.asistentes());
        e.setCliente(r.cliente());
        e.setTipoCliente(r.tipoCliente());
        e.setServicios(String.join(",", r.servicios()));
        e.setNotas(r.notas());
        e.setDescripcion(r.descripcion());
        e.setPrecio(r.precio());
        e.setEstado(r.estado());
        return e;
    }

    private Reserva aDominio(ReservaEntidad e) {
        String texto = e.getServicios();
        List<String> servicios = (texto == null || texto.isBlank()) ? List.of() : List.of(texto.split(","));
        return new ReservaBuilder()
                .id(e.getId())
                .espacio(espacios.obtener(e.getEspacioId()))
                .franja(new Franja(e.getFecha(), e.getHoraInicio(), e.getHoraFin()))
                .asistentes(e.getAsistentes())
                .cliente(e.getCliente())
                .tipoCliente(e.getTipoCliente())
                .servicios(servicios)
                .notas(e.getNotas())
                .descripcion(e.getDescripcion())
                .precio(e.getPrecio())
                .estado(e.getEstado())
                .build();
    }
}