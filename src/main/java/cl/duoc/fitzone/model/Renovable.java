package cl.duoc.fitzone.model;

// Contrato que obliga a toda membresía a poder renovarse y calcular su monto total
public interface Renovable {
    void renovar(int meses);
    double calcularTotal();
}