package cl.duoc.fitzone.model;

import java.time.LocalDate;

// Subtipo 3: Plan con entrenador personal y opción nutricional
public class MembresiaPersonalizada extends Membresia {
    private String entrenadorAsignado;
    private int sesionesMensuales;
    private boolean planNutricional;

    public MembresiaPersonalizada(int idMembresia, Socio socio, LocalDate fechaInicio, LocalDate fechaTermino,
                                  String estado, String entrenadorAsignado, int sesionesMensuales, boolean planNutricional) {
        super(idMembresia, socio, fechaInicio, fechaTermino, estado, 55000.0);
        this.entrenadorAsignado = entrenadorAsignado;
        this.sesionesMensuales = sesionesMensuales;
        this.planNutricional = planNutricional;
    }

    @Override
    public double calcularTotal() {
        double total = precioBase + (sesionesMensuales * 4000.0);
        if (planNutricional) {
            total += 10000.0;
        }
        return total;
    }

    @Override
    public int getIdTipo() { return 3; }

    @Override
    public String getTipoNombre() { return "PERSONALIZADA"; }

    @Override
    public String getDetalleResumen() {
        return "Coach: " + entrenadorAsignado + " | " + sesionesMensuales + " ses. | Nutri: " + (planNutricional ? "Sí" : "No");
    }

    public String getEntrenadorAsignado() { return entrenadorAsignado; }
    public void setEntrenadorAsignado(String entrenadorAsignado) { this.entrenadorAsignado = entrenadorAsignado; }

    public int getSesionesMensuales() { return sesionesMensuales; }
    public void setSesionesMensuales(int sesionesMensuales) { this.sesionesMensuales = sesionesMensuales; }

    public boolean isPlanNutricional() { return planNutricional; }
    public void setPlanNutricional(boolean planNutricional) { this.planNutricional = planNutricional; }
}