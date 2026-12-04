package co.edu.poli.mathshoprush.modelo;

/**
 * Cliente normal: paga sin piezas sobrantes, por lo que el vuelto que se le
 * debe entregar es exactamente la diferencia entre su pago y la compra.
 * <p>
 * Para armar un pago de este tipo se usa
 * {@link Cliente#generarPago(int, java.util.Random)}.
 * </p>
 */
public class ClienteNormal extends Cliente {

    /**
     * Crea un cliente normal.
     *
     * @param numero          número consecutivo del cliente
     * @param compra          compra que va a pagar, no nula
     * @param pago            efectivo con el que paga; su valor debe ser
     *                        igual o mayor al total de la compra
     * @param pacienciaMaxima paciencia inicial en segundos, mayor que cero
     * @throws IllegalArgumentException si el pago no cubre la compra o la
     *                                  paciencia no es positiva
     */
    public ClienteNormal(int numero, Compra compra, Efectivo pago, double pacienciaMaxima) {
        super(numero, compra, pago, pacienciaMaxima);
    }

    /**
     * Un cliente normal no agrega piezas para redondear el vuelto.
     *
     * @return siempre {@code false}
     */
    @Override
    public boolean isRedondea() {
        return false;
    }
}
