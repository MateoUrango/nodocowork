package edu.modelos.nodocowork.persistencia;

import java.time.LocalDate;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

// Spring Data crea la implementacion en tiempo de ejecucion: no hay que escribir SQL.
// findByEspacioIdAndFecha se traduce a: WHERE espacio_id = ? AND fecha = ?
public interface ReservaJpaRepository extends JpaRepository<ReservaEntidad, Integer> {

    List<ReservaEntidad> findByEspacioIdAndFecha(String espacioId, LocalDate fecha);
}