package co.edu.poli.mathshoprush.controlador;

import co.edu.poli.mathshoprush.modelo.Efectivo;
import co.edu.poli.mathshoprush.modelo.GeneradorClientes;
import co.edu.poli.mathshoprush.modelo.Jornada;
import co.edu.poli.mathshoprush.modelo.Partida;
import co.edu.poli.mathshoprush.modelo.ResumenJornada;

import java.util.Random;

/**
 * Sesión del juego: guarda la partida en curso, que comparten todas las
 * pantallas (menú, preparación de la caja, tienda y resumen).
 * <p>
 * Sigue el patrón <em>Singleton</em>: existe una única instancia, que se
 * obtiene con {@link #getInstancia()}. Así, al cambiar de pantalla, todos
 * los controladores trabajan sobre la misma {@link Partida} y el progreso
 * del jugador no se pierde.
 * </p>
 */
public final class SesionJuego {

    /**
     * Única instancia de la sesión, creada al cargar la clase.
     */
    private static final SesionJuego INSTANCIA = new SesionJuego();

    /**
     * Partida que se está jugando. Se reemplaza con {@link #nuevaPartida()}.
     */
    private Partida partida;

    /**
     * Resumen de la última jornada cerrada, que muestra la pantalla de
     * resumen. Es {@code null} si todavía no se ha cerrado ninguna.
     */
    private ResumenJornada ultimoResumen;

    /**
     * Crea la sesión con una partida nueva. Es privado para que nadie más
     * pueda crear otra instancia (patrón Singleton).
     */
    private SesionJuego() {
        nuevaPartida();
    }

    /**
     * Devuelve la única instancia de la sesión.
     *
     * @return la sesión del juego
     */
    public static SesionJuego getInstancia() {
        return INSTANCIA;
    }

    /**
     * Devuelve la partida que se está jugando.
     *
     * @return partida en curso, nunca {@code null}
     */
    public Partida getPartida() {
        return partida;
    }

    /**
     * Devuelve el resumen de la última jornada cerrada.
     *
     * @return último resumen, o {@code null} si aún no se ha cerrado ninguna
     *         jornada en esta partida
     */
    public ResumenJornada getUltimoResumen() {
        return ultimoResumen;
    }

    /**
     * Empieza una partida nueva desde el nivel 1, con la caja fuerte en $0,
     * y descarta la anterior. Los clientes se generan al azar.
     */
    public void nuevaPartida() {
        partida = new Partida(new GeneradorClientes(new Random()));
        ultimoResumen = null;
    }

    /**
     * Abre la siguiente jornada de la partida.
     * <p>
     * En la primera jornada la caja abre con la base inicial del juego
     * (R19). En las siguientes, esta versión retira de la caja fuerte una
     * base igual a la inicial si el saldo alcanza, o abre sin base si no
     * (R20), sin preguntarle nada al jugador. La pantalla de preparación de
     * la caja usa {@link #iniciarJornada(Efectivo)}, que sí respeta lo que
     * el jugador eligió.
     * </p>
     *
     * @return la jornada abierta
     * @throws IllegalStateException si la partida ya se completó o hay una
     *                               jornada sin cerrar
     */
    public Jornada iniciarJornada() {
        if (partida.esPrimeraJornada()) {
            return partida.iniciarJornada(null);
        }
        Efectivo base = Partida.baseInicial();
        if (base.total() > partida.getSaldoCajaFuerte()) {
            base = new Efectivo();
        }
        return partida.iniciarJornada(base);
    }

    /**
     * Abre la siguiente jornada con la base que el jugador eligió en la
     * pantalla de preparación de la caja (R20). En la primera jornada se
     * ignora la base y la caja abre con la base inicial del juego (R19).
     *
     * @param base efectivo que se retira de la caja fuerte; puede ser
     *             {@code null} o vacío para abrir sin base
     * @return la jornada abierta
     * @throws IllegalStateException    si la partida ya se completó o hay una
     *                                  jornada sin cerrar
     * @throws IllegalArgumentException si el valor de la base supera el saldo
     *                                  de la caja fuerte
     */
    public Jornada iniciarJornada(Efectivo base) {
        return partida.iniciarJornada(base);
    }

    /**
     * Cierra la jornada que terminó: deposita la caja en la caja fuerte,
     * avanza de nivel si corresponde (R17, R18) y guarda el resumen.
     *
     * @return resumen de la jornada cerrada
     * @throws IllegalStateException si no hay una jornada terminada por cerrar
     */
    public ResumenJornada cerrarJornada() {
        ultimoResumen = partida.finalizarJornada();
        return ultimoResumen;
    }
}
