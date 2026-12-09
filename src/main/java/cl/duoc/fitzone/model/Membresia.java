package cl.duoc.fitzone.model;

public abstract class Membresia implements Facturable {
    private int idMembresia;
    private String codigo;
    private Socio socio;
    private String estado;
    private int meses;
    private double precioBase;

    public Membresia(int idMembresia, String codigo, Socio socio, String estado, int meses, double precioBase) {
        this.idMembresia = idMembresia;
        this.codigo = codigo;
        this.socio = socio;
        this.estado = (estado == null || estado.isBlank()) ? "PENDIENTE" : estado;
        this.meses = meses;
        this.precioBase = precioBase;
    }

    public abstract String getTipoNombre();

    @Override
    public double calcularTotal(double porcentajeDescuento) {
        double base = calcularTotal();
        if (porcentajeDescuento <= 0) return base;
        if (porcentajeDescuento > 100) porcentajeDescuento = 100;
        return base - (base * (porcentajeDescuento / 100.0));
    }

    public int getIdMembresia() { return idMembresia; }
    public void setIdMembresia(int idMembresia) { this.idMembresia = idMembresia; }

    public String getCodigo() { return codigo; }
    public void setCodigo(String codigo) { this.codigo = codigo; }

    public Socio getSocio() { return socio; }
    public void setSocio(Socio socio) { this.socio = socio; }

    public String getEstado() { return estado; }
    public void setEstado(String estado) { this.estado = estado; }

    public int getMeses() { return meses; }
    public void setMeses(int meses) { this.meses = meses; }

    public double getPrecioBase() { return precioBase; }
    public void setPrecioBase(double precioBase) { this.precioBase = precioBase; }

    public abstract String getDetalleResumen();
}