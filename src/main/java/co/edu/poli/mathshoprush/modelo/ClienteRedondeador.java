package co.edu.poli.mathshoprush.modelo;

/**
 * Cliente que redondea: agrega monedas a su pago para que el vuelto que se
 * le debe entregar sea un múltiplo de $1.000 (regla R5).
 * <p>
 * Guarda cuánto dinero agregó para el redondeo, de modo que pueda decirlo
 * cuando paga. La regla se verifica al crearlo: no se puede construir un
 * cliente redondeador cuyo vuelto no sea múltiplo de $1.000 o cuyo monto de
 * redondeo no sea coherente con su pago. Después de crearlo, el jugador
 * puede pedirle sencillo con {@link #cambiarPago(Efectivo)}; en ese caso ya
 * no redondea y su monto de redondeo pasa a ser cero.
 * </p>
 * <p>
 * Para armar un pago de este tipo, primero se genera un pago normal con
 * {@link Cliente#generarPago(int, java.util.Random)} y luego se le agregan
 * las monedas con {@link #redondear(Efectivo, int)}, que devuelve el monto
 * agregado.
 * </p>
 */
public class ClienteRedondeador extends Cliente {

    /**
     * Dinero que el cliente agregó a su pago para redondear el vuelto; es
     * cero si ya pidió sencillo.
     */
    private int montoRedondeo;

    /**
     * Crea un cliente que redondea.
     *
     * @param numero          número consecutivo del cliente
     * @param compra          compra que va a pagar, no nula
     * @param pago            efectivo con el que paga, ya con las monedas
     *                        del redondeo; sin ellas debe cubrir el total
     *                        de la compra, y con ellas debe dejar un vuelto
     *                        múltiplo de $1.000
     * @param montoRedondeo   valor de las monedas que agregó para redondear,
     *                        mayor que cero y menor que $1.000
     * @param pacienciaMaxima paciencia inicial en segundos, mayor que cero
     * @throws IllegalArgumentException si el pago no cubre la compra, el
     *                                  vuelto no es múltiplo de $1.000, el
     *                                  monto de redondeo no es válido o la
     *                                  paciencia no es positiva
     */
    public ClienteRedondeador(int numero, Compra compra, Efectivo pago, int montoRedondeo,
            double pacienciaMaxima) {
        super(numero, compra, pago, pacienciaMaxima);
        if (montoRedondeo <= 0 || montoRedondeo >= 1000) {
            throw new IllegalArgumentException("El monto de redondeo debe estar entre $1 y $999");
        }
        if (pago.total() - montoRedondeo < compra.getTotal()) {
            throw new IllegalArgumentException("Sin las monedas del redondeo, el pago no cubre la compra");
        }
        if ((pago.total() - compra.getTotal()) % 1000 != 0) {
            throw new IllegalArgumentException(
                    "El vuelto de un cliente redondeador debe ser múltiplo de $1.000");
        }
        this.montoRedondeo = montoRedondeo;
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
     * Devuelve cuánto dinero agregó el cliente a su pago para redondear.
     *
     * @return monto del redondeo en pesos; cero si ya pidió sencillo
     */
    public int getMontoRedondeo() {
        return montoRedondeo;
    }

    /**
     * Cambia el pago del cliente (R9a). Al pedir sencillo el cliente deja de
     * redondear, por lo que su monto de redondeo pasa a ser cero.
     *
     * @param nuevoPago nuevo efectivo con el que paga, no nulo
     * @throws NullPointerException     si el nuevo pago es nulo
     * @throws IllegalArgumentException si el nuevo pago no cubre el total de
     *                                  la compra o es mayor que el anterior
     */
    @Override
    public void cambiarPago(Efectivo nuevoPago) {
        super.cambiarPago(nuevoPago);
        montoRedondeo = 0;
    }

    /**
     * El cliente redondeador entrega su pago y dice cuánto puso de más para
     * que el vuelto quede redondo. Si ya pidió sencillo, solo describe su
     * pago.
     * <p>
     * La frase no dice el valor del vuelto: el globo se muestra mientras el
     * jugador calcula el total, y con ese valor podría obtener el total
     * restándolo del pago sin sumar los productos.
     * </p>
     *
     * @return frase como "Tome, le pago con un billete de $10.000 y 3
     *         monedas de $100. Le doy $300 más para que el vuelto quede
     *         redondo."
     */
    @Override
    public String frasePago() {
        if (montoRedondeo > 0) {
            return fraseBase() + " Le doy " + FormatoDinero.formatear(montoRedondeo)
                    + " más para que el vuelto quede redondo.";
        }
        return fraseBase();
    }

    /**
     * Agrega al pago las monedas necesarias para que el vuelto sea un
     * múltiplo de $1.000 (regla R5).
     *
     * @param pago  pago del cliente (se modifica)
     * @param total total de la compra
     * @return valor de las monedas agregadas; {@code 0} si el vuelto ya era
     *         múltiplo de $1.000 y el pago no cambió
     */
    static int redondear(Efectivo pago, int total) {
        int resto = (pago.total() - total) % 1000;
        if (resto == 0) {
            return 0;
        }
        int monto = 1000 - resto;
        pago.agregarTodo(Efectivo.conMenorCantidadDePiezas(monto));
        return monto;
    }
}
