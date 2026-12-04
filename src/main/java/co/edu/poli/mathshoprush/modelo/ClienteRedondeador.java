package co.edu.poli.mathshoprush.modelo;

/**
 * Cliente que redondea: agrega monedas a su pago para que el vuelto que se
 * le debe entregar sea un múltiplo de $1.000 (regla R5).
 * <p>
 * Para armar un pago de este tipo, primero se genera un pago normal con
 * {@link Cliente#generarPago(int, java.util.Random)} y luego se le agregan
 * las monedas con {@link #redondear(Efectivo, int)}.
 * </p>
 */
public class ClienteRedondeador extends Cliente {

    /**
     * Crea un cliente que redondea.
     *
     * @param numero          número consecutivo del cliente
     * @param compra          compra que va a pagar, no nula
     * @param pago            efectivo con el que paga, ya con las monedas
     *                        del redondeo; su valor debe ser igual o mayor
     *                        al total de la compra
     * @param pacienciaMaxima paciencia inicial en segundos, mayor que cero
     * @throws IllegalArgumentException si el pago no cubre la compra o la
     *                                  paciencia no es positiva
     */
    public ClienteRedondeador(int numero, Compra compra, Efectivo pago, double pacienciaMaxima) {
        super(numero, compra, pago, pacienciaMaxima);
    }

    /**
     * Un cliente redondeador siempre es de los que redondean, aunque luego
     * pida sencillo.
     *
     * @return siempre {@code true}
     */
    @Override
    public boolean isRedondea() {
        return true;
    }

    /**
     * Agrega al pago las monedas necesarias para que el vuelto sea un
     * múltiplo de $1.000 (regla R5).
     *
     * @param pago  pago del cliente (se modifica)
     * @param total total de la compra
     * @return {@code true} si se agregaron piezas; {@code false} si el vuelto
     *         ya era múltiplo de $1.000 y el pago no cambió
     */
    static boolean redondear(Efectivo pago, int total) {
        int resto = (pago.total() - total) % 1000;
        if (resto == 0) {
            return false;
        }
        pago.agregarTodo(Efectivo.conMenorCantidadDePiezas(1000 - resto));
        return true;
    }
}
