package cl.duoc.fitzone.model;

/**
 * Interfaz que define el contrato de facturación para los planes del gimnasio.
 * Exige el cálculo de tarifa base, tarifa con descuento (sobrecarga) y detalle de cobro.
 */
public interface Facturable {

    /**
     * Calcula el monto total a pagar sin descuentos aplicados.
     *
     * @return Total en pesos chilenos.
     */
    double calcularTotal();

    /**
     * Método sobrecargado que calcula el total aplicando un porcentaje de descuento.
     *
     * @param porcentajeDescuento Porcentaje de rebaja (0 a 100).
     * @return Total final con el descuento aplicado.
     */
    double calcularTotal(double porcentajeDescuento);

    /**
     * Genera un resumen textual formateado para comprobante o boleta.
     *
     * @return Cadena con el detalle de facturación.
     */
    String generarDetalleBoleta();
}