package edu.modelos.nodocowork.persistencia;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface EventoJpaRepository extends JpaRepository<EventoEntidad, Long> {

    long countByTipo(String tipo);

    @Query("select coalesce(sum(e.monto), 0L) from EventoEntidad e where e.tipo = :tipo")
    long sumaMonto(@Param("tipo") String tipo);
}