package cl.duoc.fitzone.model;

public class PlanGrupal extends Membresia {
    private String disciplina;
    private int clasesSemanales;

    public PlanGrupal(int idMembresia, String codigo, Socio socio, String estado,
                      int meses, double precioBase, String disciplina, int clasesSemanales) {
        super(idMembresia, codigo, socio, estado, meses, precioBase);
        this.disciplina = disciplina;
        this.clasesSemanales = clasesSemanales;
    }

    @Override
    public String getTipoNombre() { return "GRUPAL"; }

    @Override
    public double calcularTotal() {
        return (getPrecioBase() * getMeses()) + (clasesSemanales * 3000 * getMeses());
    }

    @Override
    public String generarDetalleBoleta() {
        return "";
    }

    @Override
    public String getDetalleResumen() {
        return disciplina + " (" + clasesSemanales + " clases/sem)";
    }

    public String getDisciplina() { return disciplina; }
    public void setDisciplina(String disciplina) { this.disciplina = disciplina; }

    public int getClasesSemanales() { return clasesSemanales; }
    public void setClasesSemanales(int clasesSemanales) { this.clasesSemanales = clasesSemanales; }
}