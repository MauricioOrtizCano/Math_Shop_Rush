package co.edu.poli.mathshoprush.modelo;

/**
 * Cliente normal: paga sin piezas sobrantes (regla R4), por lo que el vuelto
 * que se le debe entregar es exactamente la diferencia entre su pago y la
 * compra.
 * <p>
 * La regla se verifica al crearlo: no se puede construir un cliente normal
 * con un pago que tenga piezas sobrantes. Después de crearlo, el jugador
 * puede pedirle sencillo con {@link #cambiarPago(Efectivo)}, y ese cambio no
 * se vuelve a verificar contra la regla.
 * </p>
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
     *                        igual o mayor al total de la compra y no debe
     *                        tener piezas sobrantes
     * @param pacienciaMaxima paciencia inicial en segundos, mayor que cero
     * @throws IllegalArgumentException si el pago no cubre la compra, tiene
     *                                  piezas sobrantes o la paciencia no
     *                                  es positiva
     */
    public ClienteNormal(int numero, Compra compra, Efectivo pago, double pacienciaMaxima) {
        super(numero, compra, pago, pacienciaMaxima);
        if (tienePiezasSobrantes(pago, compra.getTotal())) {
            throw new IllegalArgumentException("El pago de un cliente normal no puede tener piezas sobrantes");
        }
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

    /**
     * El cliente normal simplemente entrega su pago.
     *
     * @return frase como "Tome, le pago con un billete de $10.000."
     */
    @Override
    public String frasePago() {
        return fraseBase();
    }
}
