package cl.duoc.fitzone.model;

import java.time.LocalDate;

// Subtipo 2: Plan de clases grupales dirigidas (Spinning, Zumba, etc.)
public class MembresiaGrupal extends Membresia {
    private String disciplina;
    private int clasesSemanales;

    public MembresiaGrupal(int idMembresia, Socio socio, LocalDate fechaInicio, LocalDate fechaTermino,
                           String estado, String disciplina, int clasesSemanales) {
        super(idMembresia, socio, fechaInicio, fechaTermino, estado, 32000.0);
        this.disciplina = disciplina;
        this.clasesSemanales = clasesSemanales;
    }

    @Override
    public double calcularTotal() {
        int extraClases = Math.max(0, clasesSemanales - 3);
        return precioBase + (extraClases * 3000.0);
    }

    @Override
    public int getIdTipo() { return 2; }

    @Override
    public String getTipoNombre() { return "GRUPAL"; }

    @Override
    public String getDetalleResumen() {
        return disciplina + " (" + clasesSemanales + " clases/sem)";
    }

    public String getDisciplina() { return disciplina; }
    public void setDisciplina(String disciplina) { this.disciplina = disciplina; }

    public int getClasesSemanales() { return clasesSemanales; }
    public void setClasesSemanales(int clasesSemanales) { this.clasesSemanales = clasesSemanales; }
}