package cl.duoc.fitzone.model;

import java.time.LocalDate;

// Subtipo 1: Plan de sala de pesas y máquinas
public class MembresiaMusculacion extends Membresia {
    private boolean accesoMaquinas;
    private boolean evaluacionFisica;

    public MembresiaMusculacion(int idMembresia, Socio socio, LocalDate fechaInicio, LocalDate fechaTermino,
                                String estado, boolean accesoMaquinas, boolean evaluacionFisica) {
        super(idMembresia, socio, fechaInicio, fechaTermino, estado, 25000.0);
        this.accesoMaquinas = accesoMaquinas;
        this.evaluacionFisica = evaluacionFisica;
    }

    @Override
    public double calcularTotal() {
        return evaluacionFisica ? precioBase + 5000.0 : precioBase;
    }

    @Override
    public int getIdTipo() { return 1; }

    @Override
    public String getTipoNombre() { return "MUSCULACION"; }

    @Override
    public String getDetalleResumen() {
        return "Máquinas: " + (accesoMaquinas ? "Sí" : "No") + " | Eval. Física: " + (evaluacionFisica ? "Sí" : "No");
    }

    public boolean isAccesoMaquinas() { return accesoMaquinas; }
    public void setAccesoMaquinas(boolean accesoMaquinas) { this.accesoMaquinas = accesoMaquinas; }

    public boolean isEvaluacionFisica() { return evaluacionFisica; }
    public void setEvaluacionFisica(boolean evaluacionFisica) { this.evaluacionFisica = evaluacionFisica; }
}