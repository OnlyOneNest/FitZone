package cl.duoc.fitzone.model;

import java.time.LocalDate;

// Clase abstracta base: agrupa lo común de todos los planes de membresía
public abstract class Membresia implements Renovable {
    protected int idMembresia;
    protected Socio socio;
    protected LocalDate fechaInicio;
    protected LocalDate fechaTermino;
    protected String estado;
    protected double precioBase;

    protected Membresia() {
        this.estado = "ACTIVA";
    }

    protected Membresia(int idMembresia, Socio socio, LocalDate fechaInicio, LocalDate fechaTermino, String estado, double precioBase) {
        this.idMembresia = idMembresia;
        this.socio = socio;
        this.fechaInicio = fechaInicio;
        this.fechaTermino = fechaTermino;
        this.estado = estado;
        this.precioBase = precioBase;
    }

    // Extiende la fecha de término sumando meses
    @Override
    public void renovar(int meses) {
        LocalDate base = (fechaTermino != null && fechaTermino.isAfter(LocalDate.now()))
                ? fechaTermino
                : LocalDate.now();
        this.fechaTermino = base.plusMonths(meses);
        this.estado = "ACTIVA";
    }

    // Métodos que cada subtipo implementa con sus propios datos
    public abstract int getIdTipo();
    public abstract String getTipoNombre();
    public abstract String getDetalleResumen();

    public int getIdMembresia() { return idMembresia; }
    public void setIdMembresia(int idMembresia) { this.idMembresia = idMembresia; }

    public Socio getSocio() { return socio; }
    public void setSocio(Socio socio) { this.socio = socio; }

    public LocalDate getFechaInicio() { return fechaInicio; }
    public void setFechaInicio(LocalDate fechaInicio) { this.fechaInicio = fechaInicio; }

    public LocalDate getFechaTermino() { return fechaTermino; }
    public void setFechaTermino(LocalDate fechaTermino) { this.fechaTermino = fechaTermino; }

    public String getEstado() { return estado; }
    public void setEstado(String estado) { this.estado = estado; }

    public double getPrecioBase() { return precioBase; }
    public void setPrecioBase(double precioBase) { this.precioBase = precioBase; }
}