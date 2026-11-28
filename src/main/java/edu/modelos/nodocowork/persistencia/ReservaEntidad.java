package edu.modelos.nodocowork.persistencia;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.time.LocalDate;

// Fila de la tabla "reservas". Es una clase aparte del dominio: el dominio NO usa JPA.
// Los servicios se guardan como texto separado por comas (ej. "proyector,cafe") y el estado
// como su nombre ("confirmada").
@Entity
@Table(name = "reservas")
public class ReservaEntidad {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    @Column(nullable = false, length = 20)
    private String espacioId;

    @Column(nullable = false)
    private LocalDate fecha;

    @Column(nullable = false)
    private int horaInicio;

    @Column(nullable = false)
    private int horaFin;

    @Column(nullable = false)
    private int asistentes;

    @Column(nullable = false, length = 100)
    private String cliente;

    @Column(nullable = false, length = 20)
    private String tipoCliente;

    @Column(nullable = false, length = 200)
    private String servicios = "";

    @Column(length = 500)
    private String notas = "";

    @Column(nullable = false, length = 500)
    private String descripcion;

    @Column(nullable = false)
    private int precio;

    @Column(nullable = false, length = 20)
    private String estado;

    public Integer getId() { return id; }
    public void setId(Integer id) { this.id = id; }
    public String getEspacioId() { return espacioId; }
    public void setEspacioId(String espacioId) { this.espacioId = espacioId; }
    public LocalDate getFecha() { return fecha; }
    public void setFecha(LocalDate fecha) { this.fecha = fecha; }
    public int getHoraInicio() { return horaInicio; }
    public void setHoraInicio(int horaInicio) { this.horaInicio = horaInicio; }
    public int getHoraFin() { return horaFin; }
    public void setHoraFin(int horaFin) { this.horaFin = horaFin; }
    public int getAsistentes() { return asistentes; }
    public void setAsistentes(int asistentes) { this.asistentes = asistentes; }
    public String getCliente() { return cliente; }
    public void setCliente(String cliente) { this.cliente = cliente; }
    public String getTipoCliente() { return tipoCliente; }
    public void setTipoCliente(String tipoCliente) { this.tipoCliente = tipoCliente; }
    public String getServicios() { return servicios; }
    public void setServicios(String servicios) { this.servicios = servicios; }
    public String getNotas() { return notas; }
    public void setNotas(String notas) { this.notas = notas; }
    public String getDescripcion() { return descripcion; }
    public void setDescripcion(String descripcion) { this.descripcion = descripcion; }
    public int getPrecio() { return precio; }
    public void setPrecio(int precio) { this.precio = precio; }
    public String getEstado() { return estado; }
    public void setEstado(String estado) { this.estado = estado; }
}