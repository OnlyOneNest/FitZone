package cl.duoc.fitzone.model;

public class PlanMusculacion extends Membresia {
    private boolean acceso247;
    private boolean evaluacionFisica;

    public PlanMusculacion(int idMembresia, String codigo, Socio socio, String estado,
                           int meses, double precioBase, boolean acceso247, boolean evaluacionFisica) {
        super(idMembresia, codigo, socio, estado, meses, precioBase);
        this.acceso247 = acceso247;
        this.evaluacionFisica = evaluacionFisica;
    }

    @Override
    public String getTipoNombre() { return "MUSCULACION"; }

    @Override
    public double calcularTotal() {
        double total = getPrecioBase() * getMeses();
        if (acceso247) total += 5000 * getMeses();
        if (evaluacionFisica) total += 10000;
        return total;
    }

    @Override
    public String generarDetalleBoleta() {
        return "";
    }

    @Override
    public String getDetalleResumen() {
        return (acceso247 ? "Acceso 24/7" : "Horario normal") +
                (evaluacionFisica ? " + Eval. Física" : "");
    }

    public boolean isAcceso247() { return acceso247; }
    public void setAcceso247(boolean acceso247) { this.acceso247 = acceso247; }

    public boolean isEvaluacionFisica() { return evaluacionFisica; }
    public void setEvaluacionFisica(boolean evaluacionFisica) { this.evaluacionFisica = evaluacionFisica; }
}