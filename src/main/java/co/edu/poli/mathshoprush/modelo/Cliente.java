package co.edu.poli.mathshoprush.modelo;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.Random;

/**
 * Cliente de la tienda: tiene una compra, un pago (billetes y monedas) y
 * una barra de paciencia que disminuye mientras espera.
 * <p>
 * Es una clase abstracta: cada tipo de cliente ({@link ClienteNormal} y
 * {@link ClienteRedondeador}) indica si su pago incluye piezas extra para
 * que el vuelto sea redondo. Aquí también está el algoritmo que arma un
 * pago sin piezas sobrantes, que las dos subclases comparten.
 * </p>
 */
public abstract class Cliente {

    /**
     * Número consecutivo del cliente dentro de la partida.
     */
    private final int numero;

    /**
     * Compra que el cliente quiere pagar.
     */
    private final Compra compra;

    /**
     * Billetes y monedas con los que paga.
     */
    private Efectivo pago;

    /**
     * Paciencia con la que llega, en segundos.
     */
    private final double pacienciaMaxima;

    /**
     * Paciencia que le queda, en segundos.
     */
    private double pacienciaActual;

    /**
     * Crea un cliente. Solo lo llaman las subclases.
     *
     * @param numero          número consecutivo del cliente
     * @param compra          compra que va a pagar, no nula
     * @param pago            efectivo con el que paga; su valor debe ser
     *                        igual o mayor al total de la compra
     * @param pacienciaMaxima paciencia inicial en segundos, mayor que cero
     * @throws IllegalArgumentException si el pago no cubre la compra o la
     *                                  paciencia no es positiva
     */
    protected Cliente(int numero, Compra compra, Efectivo pago, double pacienciaMaxima) {
        Objects.requireNonNull(compra, "compra");
        Objects.requireNonNull(pago, "pago");
        if (pago.total() < compra.getTotal()) {
            throw new IllegalArgumentException("El pago no cubre el total de la compra");
        }
        if (pacienciaMaxima <= 0) {
            throw new IllegalArgumentException("La paciencia debe ser positiva");
        }
        this.numero = numero;
        this.compra = compra;
        this.pago = pago.copia();
        this.pacienciaMaxima = pacienciaMaxima;
        this.pacienciaActual = pacienciaMaxima;
    }

    /**
     * Devuelve el número del cliente.
     *
     * @return número consecutivo
     */
    public int getNumero() {
        return numero;
    }

    /**
     * Devuelve la compra del cliente.
     *
     * @return compra
     */
    public Compra getCompra() {
        return compra;
    }

    /**
     * Devuelve una copia del efectivo con el que paga el cliente.
     *
     * @return copia del pago
     */
    public Efectivo getPago() {
        return pago.copia();
    }

    /**
     * Calcula el vuelto que se le debe entregar.
     *
     * @return pago menos total de la compra, en pesos
     */
    public int getVueltoEsperado() {
        return pago.total() - compra.getTotal();
    }

    /**
     * Indica si este cliente es de los que agregan piezas para redondear el
     * vuelto. Depende del tipo de cliente y no cambia aunque luego pida
     * sencillo con {@link #cambiarPago(Efectivo)}.
     *
     * @return {@code true} si es un cliente que redondea
     */
    public abstract boolean isRedondea();

    /**
     * Devuelve lo que dice el cliente cuando entrega su pago. Cada tipo de
     * cliente lo expresa a su manera (polimorfismo) y la interfaz lo puede
     * mostrar en un globo de texto junto al cliente. El texto se calcula con
     * el pago actual, por lo que cambia si el cliente pide sencillo.
     *
     * @return frase del cliente, nunca nula
     */
    public abstract String frasePago();

    /**
     * Frase básica que describe las piezas con las que paga el cliente.
     * Las subclases la usan como punto de partida de su frase.
     *
     * @return texto como "Tome, le pago con un billete de $10.000."
     */
    protected String fraseBase() {
        return "Tome, le pago con " + describir(pago) + ".";
    }

    /**
     * Devuelve la paciencia inicial del cliente.
     *
     * @return paciencia máxima en segundos
     */
    public double getPacienciaMaxima() {
        return pacienciaMaxima;
    }

    /**
     * Devuelve la paciencia que le queda al cliente.
     *
     * @return paciencia actual en segundos (nunca negativa)
     */
    public double getPacienciaActual() {
        return pacienciaActual;
    }

    /**
     * Devuelve la paciencia restante como fracción de la inicial.
     *
     * @return valor entre 0 y 1
     */
    public double getFraccionPaciencia() {
        return pacienciaActual / pacienciaMaxima;
    }

    /**
     * Reduce la paciencia del cliente.
     *
     * @param segundos tiempo consumido, no negativo
     */
    public void consumirPaciencia(double segundos) {
        pacienciaActual = Math.max(0, pacienciaActual - Math.max(0, segundos));
    }

    /**
     * Indica si la paciencia se agotó.
     *
     * @return {@code true} si ya no le queda paciencia
     */
    public boolean sinPaciencia() {
        return pacienciaActual <= 0;
    }

    /**
     * Cambia el pago del cliente cuando el jugador le pide sencillo (R9a).
     * El nuevo pago puede tener menor valor que el anterior (por ejemplo,
     * el total redondeado al siguiente múltiplo de $1.000, o el valor
     * exacto), pero debe seguir cubriendo el total de la compra.
     *
     * @param nuevoPago nuevo efectivo con el que paga, no nulo
     * @throws NullPointerException     si el nuevo pago es nulo
     * @throws IllegalArgumentException si el nuevo pago no cubre el total de
     *                                  la compra o es mayor que el pago
     *                                  anterior
     */
    public void cambiarPago(Efectivo nuevoPago) {
        Objects.requireNonNull(nuevoPago, "nuevoPago");
        int valor = nuevoPago.total();
        if (valor < compra.getTotal()) {
            throw new IllegalArgumentException("El nuevo pago no cubre el total de la compra");
        }
        if (valor > pago.total()) {
            throw new IllegalArgumentException("El nuevo pago no puede ser mayor que el anterior");
        }
        this.pago = nuevoPago.copia();
    }

    /**
     * Genera un pago que cubre el total sin piezas sobrantes: si se retira
     * cualquier billete o moneda, el valor restante ya no alcanza el total
     * (regla R4).
     *
     * @param total total de la compra, múltiplo de 50 y mayor que cero
     * @param azar  fuente de aleatoriedad
     * @return efectivo con el que pagaría el cliente
     * @throws IllegalArgumentException si el total no es válido
     */
    protected static Efectivo generarPago(int total, Random azar) {
        if (total <= 0 || total % 50 != 0) {
            throw new IllegalArgumentException("El total debe ser un múltiplo de 50 mayor que cero");
        }
        List<Denominacion> piezas = new ArrayList<>();
        int restante = total;
        while (restante > 0) {
            List<Denominacion> menoresOIguales = new ArrayList<>();
            Denominacion siguienteMayor = null;
            for (Denominacion d : Denominacion.values()) {
                if (d.getValor() <= restante) {
                    menoresOIguales.add(d);
                } else {
                    siguienteMayor = d;
                }
            }
            if (siguienteMayor != null
                    && (menoresOIguales.isEmpty() || azar.nextDouble() < 0.6)) {
                piezas.add(siguienteMayor);
                break;
            }
            Denominacion elegida;
            if (menoresOIguales.size() == 1 || azar.nextDouble() < 0.7) {
                elegida = menoresOIguales.get(0);
            } else {
                elegida = menoresOIguales.get(azar.nextInt(Math.min(3, menoresOIguales.size())));
            }
            piezas.add(elegida);
            restante -= elegida.getValor();
        }
        quitarSobrantes(piezas, total);
        Efectivo pago = new Efectivo();
        for (Denominacion d : piezas) {
            pago.agregar(d);
        }
        return pago;
    }

    /**
     * Elimina las piezas que sobran para que ninguna se pueda retirar sin
     * dejar de cubrir el total.
     *
     * @param piezas piezas del pago (se modifica la lista)
     * @param total  total de la compra
     */
    private static void quitarSobrantes(List<Denominacion> piezas, int total) {
        piezas.sort((a, b) -> Integer.compare(a.getValor(), b.getValor()));
        int suma = 0;
        for (Denominacion d : piezas) {
            suma += d.getValor();
        }
        boolean huboCambio = true;
        while (huboCambio) {
            huboCambio = false;
            for (int i = 0; i < piezas.size(); i++) {
                if (suma - piezas.get(i).getValor() >= total) {
                    suma -= piezas.get(i).getValor();
                    piezas.remove(i);
                    huboCambio = true;
                    break;
                }
            }
        }
    }

    /**
     * Indica si el pago tiene alguna pieza sobrante, es decir, si se puede
     * retirar un billete o moneda y aun así cubrir el total (regla R4).
     *
     * @param pago  efectivo a revisar
     * @param total total de la compra
     * @return {@code true} si sobra al menos una pieza
     */
    protected static boolean tienePiezasSobrantes(Efectivo pago, int total) {
        for (Denominacion d : Denominacion.values()) {
            if (pago.cantidad(d) > 0) {
                Efectivo menos = pago.copia();
                menos.quitar(d);
                if (menos.total() >= total) {
                    return true;
                }
            }
        }
        return false;
    }

    /**
     * Describe un efectivo en palabras, de la pieza de mayor valor a la de
     * menor valor.
     *
     * @param efectivo efectivo a describir
     * @return texto como "un billete de $10.000 y 3 monedas de $100"
     */
    protected static String describir(Efectivo efectivo) {
        List<String> partes = new ArrayList<>();
        for (Denominacion d : Denominacion.values()) {
            int n = efectivo.cantidad(d);
            if (n == 0) {
                continue;
            }
            if (n == 1) {
                partes.add((d.esBillete() ? "un billete" : "una moneda") + " de " + d.getEtiqueta());
            } else {
                partes.add(n + (d.esBillete() ? " billetes" : " monedas") + " de " + d.getEtiqueta());
            }
        }
        if (partes.size() <= 1) {
            return String.join("", partes);
        }
        String ultima = partes.remove(partes.size() - 1);
        return String.join(", ", partes) + " y " + ultima;
    }
}
