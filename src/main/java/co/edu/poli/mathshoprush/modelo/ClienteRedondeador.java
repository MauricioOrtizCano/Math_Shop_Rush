package co.edu.poli.mathshoprush.modelo;

/**
 * Cliente que redondea: agrega monedas a su pago para que el vuelto que se
 * le debe entregar sea un múltiplo de $1.000 (regla R5).
 * <p>
 * La regla se verifica al crearlo: no se puede construir un cliente
 * redondeador cuyo vuelto no sea múltiplo de $1.000. Después de crearlo, el
 * jugador puede pedirle sencillo con {@link #cambiarPago(Efectivo)}, y ese
 * cambio no se vuelve a verificar contra la regla.
 * </p>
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
     *                        al total de la compra y dejar un vuelto
     *                        múltiplo de $1.000
     * @param pacienciaMaxima paciencia inicial en segundos, mayor que cero
     * @throws IllegalArgumentException si el pago no cubre la compra, el
     *                                  vuelto no es múltiplo de $1.000 o la
     *                                  paciencia no es positiva
     */
    public ClienteRedondeador(int numero, Compra compra, Efectivo pago, double pacienciaMaxima) {
        super(numero, compra, pago, pacienciaMaxima);
        if ((pago.total() - compra.getTotal()) % 1000 != 0) {
            throw new IllegalArgumentException(
                    "El vuelto de un cliente redondeador debe ser múltiplo de $1.000");
        }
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
     * El cliente redondeador entrega su pago y avisa que puso monedas de más
     * para que el vuelto quede redondo. Si ya pidió sencillo y su vuelto ya
     * no es redondo, solo describe su pago.
     *
     * @return frase como "Tome, le pago con un billete de $10.000 y 2
     *         monedas de $100. Le doy monedas de más para que me devuelva
     *         justo $5.000."
     */
    @Override
    public String frasePago() {
        int vuelto = getVueltoEsperado();
        if (vuelto > 0 && vuelto % 1000 == 0) {
            return fraseBase() + " Le doy monedas de más para que me devuelva justo "
                    + FormatoDinero.formatear(vuelto) + ".";
        }
        return fraseBase();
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
