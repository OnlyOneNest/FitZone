package cl.duoc.fitzone.model;

// Representa a un cliente del gimnasio (equivale a la tabla 'socio' en MySQL)
public class Socio {
    private int idSocio;
    private String rut;
    private String nombre;
    private String apellido;
    private String correo;
    private String telefono;

    public Socio() {
    }

    // Constructor completo (cuando se lee un socio existente desde MySQL)
    public Socio(int idSocio, String rut, String nombre, String apellido, String correo, String telefono) {
        this.idSocio = idSocio;
        this.rut = rut;
        this.nombre = nombre;
        this.apellido = apellido;
        this.correo = correo;
        this.telefono = telefono;
    }

    // Constructor sin ID (cuando se crea un socio nuevo desde el formulario)
    public Socio(String rut, String nombre, String apellido, String correo, String telefono) {
        this(0, rut, nombre, apellido, correo, telefono);
    }

    public int getIdSocio() { return idSocio; }
    public void setIdSocio(int idSocio) { this.idSocio = idSocio; }

    public String getRut() { return rut; }
    public void setRut(String rut) { this.rut = rut; }

    public String getNombre() { return nombre; }
    public void setNombre(String nombre) { this.nombre = nombre; }

    public String getApellido() { return apellido; }
    public void setApellido(String apellido) { this.apellido = apellido; }

    public String getCorreo() { return correo; }
    public void setCorreo(String correo) { this.correo = correo; }

    public String getTelefono() { return telefono; }
    public void setTelefono(String telefono) { this.telefono = telefono; }

    // Une nombre y apellido para mostrarlo limpio en la tabla
    public String getNombreCompleto() {
        return nombre + " " + apellido;
    }

    @Override
    public String toString() {
        return rut + " - " + getNombreCompleto();
    }
}