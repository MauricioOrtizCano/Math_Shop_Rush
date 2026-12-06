package co.edu.poli.mathshoprush.modelo;

/**
 * Preparación de la caja antes de abrir la tienda: el jugador elige qué
 * billetes y monedas retira de la caja fuerte para usarlos como base del día
 * (regla R20).
 * <p>
 * La caja fuerte guarda un saldo en pesos, no piezas sueltas, así que el
 * jugador puede elegir cualquier combinación de denominaciones mientras su
 * valor total no supere el saldo disponible. Esta clase solo lleva la cuenta
 * de lo que se ha elegido; el retiro real de la caja fuerte ocurre cuando se
 * abre la jornada con {@link Partida#iniciarJornada(Efectivo)}.
 * </p>
 */
public class PreparacionCaja {

    /**
     * Dinero que hay en la caja fuerte al empezar a preparar la caja, en
     * pesos.
     */
    private final int saldoCajaFuerte;

    /**
     * Billetes y monedas que el jugador ha elegido como base.
     */
    private final Efectivo base = new Efectivo();

    /**
     * Crea una preparación con la base vacía.
     *
     * @param saldoCajaFuerte dinero disponible en la caja fuerte, en pesos,
     *                        no negativo
     * @throws IllegalArgumentException si el saldo es negativo
     */
    public PreparacionCaja(int saldoCajaFuerte) {
        if (saldoCajaFuerte < 0) {
            throw new IllegalArgumentException("El saldo de la caja fuerte no puede ser negativo");
        }
        this.saldoCajaFuerte = saldoCajaFuerte;
    }

    /**
     * Devuelve el dinero que había en la caja fuerte al empezar.
     *
     * @return saldo inicial de la caja fuerte, en pesos
     */
    public int getSaldoCajaFuerte() {
        return saldoCajaFuerte;
    }

    /**
     * Devuelve cuánto dinero le queda a la caja fuerte después de retirar la
     * base elegida.
     *
     * @return saldo de la caja fuerte menos el valor de la base, en pesos
     */
    public int getSaldoDisponible() {
        return saldoCajaFuerte - base.total();
    }

    /**
     * Devuelve el valor de la base elegida.
     *
     * @return valor total de la base, en pesos
     */
    public int getTotalBase() {
        return base.total();
    }

    /**
     * Devuelve cuántas piezas de una denominación hay en la base.
     *
     * @param denominacion denominación consultada, no nula
     * @return número de piezas elegidas
     */
    public int cantidad(Denominacion denominacion) {
        return base.cantidad(denominacion);
    }

    /**
     * Devuelve una copia de la base elegida, lista para abrir la jornada.
     *
     * @return copia independiente de la base
     */
    public Efectivo getBase() {
        return base.copia();
    }

    /**
     * Indica si todavía se puede agregar una pieza de la denominación sin
     * superar el saldo de la caja fuerte.
     *
     * @param denominacion denominación consultada, no nula
     * @return {@code true} si su valor cabe en el saldo disponible
     */
    public boolean puedeAgregar(Denominacion denominacion) {
        return denominacion.getValor() <= getSaldoDisponible();
    }

    /**
     * Agrega una pieza a la base, si el saldo alcanza.
     *
     * @param denominacion denominación a agregar, no nula
     * @return {@code true} si se agregó; {@code false} si el saldo
     *         disponible no alcanza y la base no cambió
     */
    public boolean agregar(Denominacion denominacion) {
        if (!puedeAgregar(denominacion)) {
            return false;
        }
        base.agregar(denominacion);
        return true;
    }

    /**
     * Quita una pieza de la base, que vuelve a contar como saldo disponible.
     *
     * @param denominacion denominación a quitar, no nula
     * @return {@code true} si se quitó; {@code false} si no había ninguna
     *         pieza de esa denominación
     */
    public boolean quitar(Denominacion denominacion) {
        if (base.cantidad(denominacion) == 0) {
            return false;
        }
        base.quitar(denominacion);
        return true;
    }

    /**
     * Quita todas las piezas de la base.
     */
    public void vaciar() {
        base.vaciar();
    }

    /**
     * Reemplaza la base elegida por la base inicial del juego
     * ({@link Partida#baseInicial()}), si el saldo de la caja fuerte alcanza.
     *
     * @return {@code true} si se usó la base inicial; {@code false} si el
     *         saldo no alcanza y la base no cambió
     */
    public boolean usarBaseInicial() {
        Efectivo inicial = Partida.baseInicial();
        if (inicial.total() > saldoCajaFuerte) {
            return false;
        }
        base.vaciar();
        base.agregarTodo(inicial);
        return true;
    }
}
